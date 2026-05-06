CREATE DATABASE IF NOT EXISTS `never-miss`;

USE `never-miss`;

DROP TABLE IF EXISTS `extracted_item_file_relation`;
DROP TABLE IF EXISTS `sys_file`;
DROP TABLE IF EXISTS `extracted_item`;
DROP TABLE IF EXISTS `raw_message`;
DROP TABLE IF EXISTS `sys_user_group_relation`;
DROP TABLE IF EXISTS `sys_group`;
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `markdown_file`;

CREATE TABLE `sys_user` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `tenant_id` varchar(64) NOT NULL COMMENT '企业/租户ID',
    `platform_type` tinyint(4) NOT NULL COMMENT '平台类型: 1-飞书, 2-企业微信',
    `open_id` varchar(128) NOT NULL COMMENT '第三方平台唯一标识',
    `union_id` varchar(128) DEFAULT NULL COMMENT '跨应用唯一标识',
    `nickname` varchar(64) NOT NULL COMMENT '昵称',
    `avatar_url` varchar(512) DEFAULT NULL COMMENT '头像URL',
    `email` varchar(128) DEFAULT NULL COMMENT '邮箱',
    `mobile` varchar(20) DEFAULT NULL COMMENT '手机号',
    `status` tinyint(4) DEFAULT '1' COMMENT '状态: 1-正常, 0-禁用, 2-临时',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_platform_openid` (`platform_type`, `open_id`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业授权用户表';

CREATE TABLE `sys_group` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `tenant_id` varchar(64) NOT NULL COMMENT '企业/租户ID',
    `platform_type` tinyint(4) NOT NULL COMMENT '平台类型: 1-飞书, 2-企业微信',
    `open_chat_id` varchar(128) NOT NULL COMMENT '第三方平台群聊ID',
    `name` varchar(128) NOT NULL COMMENT '群名称',
    `member_count` int(11) DEFAULT '0' COMMENT '成员总数',
    `avatar_url` varchar(512) DEFAULT NULL COMMENT '群头像URL',
    `status` tinyint(4) DEFAULT '1' COMMENT '状态: 1-正常, 0-解散/机器人移出',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_platform_chatid` (`platform_type`, `open_chat_id`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业授权群组表';

CREATE TABLE `sys_user_group_relation` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `user_id` bigint(20) NOT NULL COMMENT '用户ID',
    `group_id` bigint(20) NOT NULL COMMENT '群组ID',
    `is_monitoring` tinyint(4) DEFAULT '1' COMMENT '是否监控: 1-开启, 0-关闭',
    `join_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_group` (`user_id`, `group_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户与群组关系表';

CREATE TABLE `raw_message` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `tenant_id` varchar(64) NOT NULL COMMENT '企业/租户ID',
    `group_id` bigint(20) NOT NULL COMMENT '所属群组ID',
    `idempotency_key` varchar(128) NOT NULL COMMENT '幂等键',
    `platform_type` tinyint(4) NOT NULL COMMENT '平台类型',
    `event_id` varchar(128) DEFAULT NULL COMMENT '第三方事件ID',
    `message_id` varchar(128) NOT NULL COMMENT '第三方消息ID',
    `parent_id` varchar(128) DEFAULT NULL COMMENT '父消息ID',
    `sender_open_id` varchar(128) NOT NULL COMMENT '发送人OpenID',
    `text` text COMMENT '文本消息内容',
    `message_type` varchar(32) NOT NULL DEFAULT 'text' COMMENT '消息类型: text/image/file/folder',
    `image_key` varchar(255) DEFAULT NULL COMMENT '飞书图片资源标识',
    `file_key` varchar(255) DEFAULT NULL COMMENT '飞书文件资源标识',
    `file_name` varchar(255) DEFAULT NULL COMMENT '文件名称',
    `raw_payload` text COMMENT '飞书原始消息体',
    `processed` tinyint(4) DEFAULT '0' COMMENT '0-未处理, 1-处理中, 2-处理成功, 3-处理失败',
    `text_hash` char(64) DEFAULT NULL COMMENT '文本SHA256哈希',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_idempotency` (`idempotency_key`),
    KEY `idx_group_status` (`group_id`, `processed`),
    KEY `idx_message_id` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='原始消息流水表';

CREATE TABLE `extracted_item` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `tenant_id` varchar(64) NOT NULL COMMENT '企业/租户ID',
    `group_id` bigint(20) NOT NULL COMMENT '所属群组ID',
    `source_msg_ids` json NOT NULL COMMENT '原始消息ID列表',
    `owners` json DEFAULT NULL COMMENT '负责人列表',
    `item_type` varchar(32) NOT NULL COMMENT '产物类型: TASK/SCHEDULE/FILE/INSIGHT',
    `title` varchar(255) NOT NULL COMMENT '标题',
    `content` text COMMENT '详细内容',
    `priority` varchar(16) DEFAULT 'P2' COMMENT '优先级',
    `due_time` datetime DEFAULT NULL COMMENT '截止时间',
    `ai_reasoning` text COMMENT 'AI判断依据',
    `importance_percentage` tinyint(4) DEFAULT '0' COMMENT '重要度 0-100',
    `tag` varchar(255) DEFAULT NULL COMMENT '标签',
    `file_count` int(11) DEFAULT '0' COMMENT '文件数量',
    `status` tinyint(4) DEFAULT '0' COMMENT '状态: 0-待处理, 1-已处理',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_group_type` (`group_id`, `item_type`),
    KEY `idx_due_time` (`due_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI结构化产出表';

drop table if exists `sys_file`;
CREATE TABLE `sys_file` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `tenant_id` varchar(64) NOT NULL COMMENT '企业/租户ID',
    `group_id` bigint(20) NOT NULL COMMENT '群组ID',
    `message_id` varchar(128) NOT NULL COMMENT '原始消息ID',
    `extracted_item_id` bigint(20) DEFAULT NULL COMMENT '关联AI产出ID',
    `sender_open_id` varchar(128) NOT NULL COMMENT '发送人OpenID',
    `platform_type` tinyint(4) NOT NULL COMMENT '平台类型',
    `file_type` varchar(32) NOT NULL COMMENT '文件类型: image/file/folder',
    `image_key` varchar(255) DEFAULT NULL COMMENT '飞书图片资源标识',
    `file_key` varchar(255) DEFAULT NULL COMMENT '飞书文件资源标识',
    `file_name` varchar(255) DEFAULT NULL COMMENT '文件名称',
    `storage_path` varchar(512) DEFAULT NULL COMMENT '文件服务器存储路径',
    `file_size` bigint(20) DEFAULT '0' COMMENT '文件大小（字节数）',
    `access_url` varchar(512) DEFAULT NULL COMMENT '前端访问URL',
    `sync_status` tinyint(4) DEFAULT '0' COMMENT '同步状态: 1-待同步, 2-成功, 3-失败',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_message_id` (`message_id`),
    KEY `idx_group_id` (`group_id`),
    KEY `idx_extracted_item_id` (`extracted_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件资产表';

CREATE TABLE `extracted_item_file_relation` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `extracted_item_id` bigint(20) NOT NULL COMMENT '关联 extracted_item.id',
    `sys_file_id` bigint(20) NOT NULL COMMENT '关联 sys_file.id',
    `relation_type` varchar(32) DEFAULT 'ATTACHMENT' COMMENT '关联类型',
    `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_item_file` (`extracted_item_id`, `sys_file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI结果与文件关联表';

CREATE TABLE `markdown_file` (
                                 `id` bigint(20) NOT NULL COMMENT '主键ID',
                                 `tenant_id` varchar(64) NOT NULL COMMENT '企业/租户ID',
                                 `group_id` bigint(20) DEFAULT NULL COMMENT '所属群组ID',
                                 `file_name` varchar(255) NOT NULL COMMENT '文件名称',
                                 `file_path` varchar(512) DEFAULT NULL COMMENT '文件路径（相对路径）',
                                 `content` longtext COMMENT 'markdown内容',
                                 `file_size` bigint(20) DEFAULT '0' COMMENT '文件大小（字节数）',
                                 `file_extension` varchar(16) DEFAULT '.md' COMMENT '文件类型扩展名',
                                 `extracted_item_id` bigint(20) DEFAULT NULL COMMENT '关联的提取项ID',
                                 `source_message_ids` text DEFAULT NULL COMMENT '源消息ID列表',
                                 `version` int(11) DEFAULT '0' COMMENT '版本号（用于乐观锁）',
                                 `status` tinyint(4) DEFAULT '0' COMMENT '状态（0:正常, 1:已删除, 2:归档）',
                                 `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                 `created_by` bigint(20) DEFAULT NULL COMMENT '创建人ID',
                                 `updated_by` bigint(20) DEFAULT NULL COMMENT '更新人ID',
                                 `file_hash` varchar(64) DEFAULT NULL COMMENT '文件哈希值（用于去重）',
                                 `is_template` tinyint(1) DEFAULT '0' COMMENT '是否为模板文件',
                                 `template_type` varchar(32) DEFAULT NULL COMMENT '模板类型（如：会议纪要、任务清单等）',
                                 `tags` varchar(512) DEFAULT NULL COMMENT '标签（多个标签用逗号分隔）',
                                 `description` varchar(500) DEFAULT NULL COMMENT '描述信息',
                                 PRIMARY KEY (`id`),
                                 KEY `idx_tenant_status` (`tenant_id`, `status`),
                                 KEY `idx_group_id` (`group_id`),
                                 KEY `idx_extracted_item_id` (`extracted_item_id`),
                                 KEY `idx_file_hash` (`file_hash`),
                                 KEY `idx_template` (`is_template`, `template_type`),
                                 KEY `idx_created_at` (`created_at`),
                                 KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Markdown文件存储表';
