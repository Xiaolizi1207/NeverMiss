package com.nevermiss.controller;

import com.nevermiss.object.Message;
import com.nevermiss.service.TogatherMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
public class WebSocketChat {
    private final TogatherMessage togatherMessage;
    private List<String> result = new ArrayList<>(); // 存储总结结果
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    public WebSocketChat(TogatherMessage togatherMessage, SimpMessagingTemplate simpMessagingTemplate) {
        this.togatherMessage = togatherMessage;
        this.simpMessagingTemplate = simpMessagingTemplate;
    }
    @MessageMapping("/group/{roomId}/chat")//接收消息
    @SendTo ("/topic/group/{roomId}")//广播给所有订阅者
    public Message  chat(@DestinationVariable String roomId, @Payload Message message){
        System.out.println(message.getUsername() + "发送了消息，内容为：" + message.getContent());
        message.setType("CHAT");
        message.set_id(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        message.setTimestamp(ZonedDateTime.now(ZoneId.systemDefault()).format(formatter));
        message.setSystem(false);
        message.setSaved(true);
        message.setDistributed(true);
        String summary = togatherMessage.addMessage(message);
        System.out.println("总结结果：" + summary);
        // 如果触发 summary，总结也为广播消息返回
        if(summary != null){
            Message systemMsg = new Message();
            systemMsg.set_id(UUID.randomUUID().toString());
            systemMsg.setUsername("系统总结");
            systemMsg.setContent(summary); // summary 直接塞进去（Markdown）
            systemMsg.setType("SYSTEM"); // 区分消息类型
            systemMsg.setTimestamp(ZonedDateTime.now().format(formatter));
            systemMsg.setSystem(true);

            simpMessagingTemplate.convertAndSend("/topic/group/" + roomId, systemMsg);
        }
        return message;
    }
}
