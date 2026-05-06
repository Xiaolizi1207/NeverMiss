package com.nevermiss.object;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Message {
    private String type; //消息类型,有2种，聊天,文件
    private String _id; //消息id
    private String senderId; ///发送者id
    private String content;
    private String avatar;
    private String username;
    private String timestamp;
    private boolean system;
    private boolean saved;
    private boolean distributed;
    //后续在根据优化添加
}
