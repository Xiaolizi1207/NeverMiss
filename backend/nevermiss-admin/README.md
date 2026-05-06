# nevermiss-admin

`nevermiss-admin` 是一个面向群聊消息智能提取场景的后端服务。项目负责接入飞书群消息，将消息流解耦后落库，再调用外部 AI 服务提炼任务、日程、文件和洞察结果，最后向前端提供统计与分页查询接口。

## 技术栈

- Java 21
- Spring Boot 3
- MyBatis-Plus
- MySQL
- Redis / Redisson
- WebSocket / STOMP
- Spring Security
- Feishu OpenAPI SDK

## 核心能力

- 接收飞书群消息事件
- 通过 Redis Stream 做消息缓冲和解耦
- 将原始消息持久化到 MySQL
- 定时批量调用 Python AI 服务
- 存储 AI 结构化提取结果
- 提供洞察统计和任务分页查询接口

## 模块图

```mermaid
flowchart LR
    A[Feishu Platform] --> B[FeishuMessageServiceImpl<br/>飞书事件接入]
    B --> C[Redis Stream<br/>feishu:message:stream]

    C --> D[FeishuMessageConsumer<br/>消息消费/过滤]
    D --> E[(MySQL<br/>raw_message)]
    B --> F[(MySQL<br/>sys_group / sys_user / sys_user_group_relation)]

    E --> G[AiTaskDispatchJob<br/>定时分发待处理消息]
    G --> H[AiHttpClientServiceImpl<br/>异步 HTTP 调用]
    H --> I[Python AI Service<br/>127.0.0.1:8000]
    I --> H
    H --> J[(MySQL<br/>extracted_item)]

    K[InsightController] --> L[GroupServiceImpl]
    L --> F
    L --> E
    L --> J

    M[WebSocketConfig / GroupController<br/>实时群聊演示模块] --> N[STOMP WebSocket Client]

    O[SecurityConfig / CorsConfig] -.全局配置.-> K
    O -.全局配置.-> M
    P[AiThreadPoolConfig] -.异步线程池.-> H
    Q[StreamGroupInit / FeishuMessageTaskRunner] -.应用启动初始化.-> B
    Q -.应用启动初始化.-> D
```

## 主业务时序图

```mermaid
sequenceDiagram
    participant FS as Feishu
    participant FM as FeishuMessageServiceImpl
    participant RS as Redis Stream
    participant FC as FeishuMessageConsumer
    participant DB as MySQL
    participant JOB as AiTaskDispatchJob
    participant AIHTTP as AiHttpClientServiceImpl
    participant PY as Python AI Service
    participant API as InsightController
    participant SVC as GroupServiceImpl

    FS->>FM: 推送群消息事件
    FM->>RS: add(message fields)

    loop 每 3 秒
        FC->>RS: readGroup(count=10)
        RS-->>FC: 未投递消息
        FC->>FC: 文本过滤/L1 规则
        FC->>DB: insert raw_message
        FC->>RS: ack
    end

    loop 每 30 秒
        JOB->>SVC: getPendingMessages()
        SVC->>DB: query raw_message(processed=0)
        DB-->>SVC: pending messages
        SVC-->>JOB: 待处理消息

        JOB->>JOB: 按 groupId 分组
        JOB->>SVC: updateProcessedStatus(..., 1)
        SVC->>DB: update raw_message

        JOB->>AIHTTP: callPythonAgentAsync(batchDTO)
        AIHTTP->>PY: POST /api/analyze_group_messages
        PY-->>AIHTTP: AI 结构化结果 JSON
        AIHTTP->>SVC: saveBatch(extractedItems)
        SVC->>DB: insert extracted_item

        alt AI 调用失败
            AIHTTP->>SVC: updateProcessedStatus(..., 3)
            SVC->>DB: update raw_message
        end
    end

    API->>SVC: getStats / getTaskPage
    SVC->>DB: query sys_user_group_relation + extracted_item
    DB-->>SVC: 统计/分页结果
    SVC-->>API: VO / PageDTO
```

## 入群同步时序图

```mermaid
sequenceDiagram
    participant FS as Feishu
    participant FM as FeishuMessageServiceImpl
    participant LARK as Feishu OpenAPI
    participant DB as MySQL
    participant SVC as GroupServiceImpl

    FS->>FM: 机器人被拉入群
    FM->>LARK: 获取群信息
    LARK-->>FM: chat info
    FM->>SVC: createGroup()
    SVC->>DB: insert sys_group

    FM->>LARK: 获取群成员
    LARK-->>FM: members
    FM->>DB: select/insert sys_user
    FM->>DB: insert sys_user_group_relation
    FM->>DB: update sys_group.member_count
```

## 主要模块说明

### 1. 飞书接入层

- `FeishuMessageServiceImpl`
- 职责：接收飞书事件、监听机器人入群、接收群消息、写入 Redis Stream

### 2. 消息缓冲层

- Redis Stream `feishu:message:stream`
- 职责：削峰、解耦、避免飞书事件处理和数据库落库强绑定

### 3. 消费落库层

- `FeishuMessageConsumer`
- 职责：消费 Stream、过滤低价值消息、写入 `raw_message`

### 4. AI 调度层

- `AiTaskDispatchJob`
- 职责：扫描 `processed=0` 的消息，按群组打包成批次任务

### 5. AI 调用层

- `AiHttpClientServiceImpl`
- 职责：异步调用 Python 服务，解析返回结果，写入 `extracted_item`

### 6. 查询接口层

- `InsightController`
- `GroupServiceImpl`
- 职责：统计今日洞察、高优先级事项、分页查询 AI 提取结果

### 7. 辅助模块

- `AiThreadPoolConfig`：AI 异步线程池
- `SecurityConfig`：接口安全配置
- `CorsConfig`：跨域配置
- `WebSocketConfig`、`GroupController`：WebSocket 演示模块
- `StreamGroupInit`、`FeishuMessageTaskRunner`：应用启动初始化

## 数据表概览

- `sys_user`：用户信息
- `sys_group`：群组信息
- `sys_user_group_relation`：用户与群组关系
- `raw_message`：原始消息流水
- `extracted_item`：AI 提取后的结构化结果

初始化 SQL 见 [`init.sql`](./init.sql)。

## 本地运行前提

启动项目前，需要准备以下依赖：

- MySQL
- Redis
- 飞书应用配置
- Python AI 服务，默认地址为 `http://127.0.0.1:8000/api/analyze_group_messages`

默认配置位于 `src/main/resources/application.yml`。

## 启动方式

```bash
mvn spring-boot:run
```

或使用 Maven Wrapper：

```bash
./mvnw spring-boot:run
```

## 当前状态说明

项目核心链路已经成型，但仍处于偏早期阶段，主要体现在：

- 配置文件中仍存在明文敏感信息
- `SecurityConfig` 当前基本为放开状态
- 部分 Controller 仍是空壳或演示代码
- 自动化测试覆盖较弱
- 日志与异常治理仍需增强

更准确地说，这是一个已经跑通主业务闭环、但还未完成生产化治理的后端项目。
