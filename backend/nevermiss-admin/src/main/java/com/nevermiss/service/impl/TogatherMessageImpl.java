package com.nevermiss.service.impl;

import com.nevermiss.object.Message;
import com.nevermiss.service.TogatherMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TogatherMessageImpl implements TogatherMessage {
    private static final int TRIGGER_THRESHOLD = 5; //触发阈值，超过五条消息，就触发
    private int count = 0;
    private final RestTemplate restTemplate = new RestTemplate(); // 创建RestTemplate对象
    private static final String API_URL = "http://127.0.0.1:8000";
    private String summaryResult;

    //    private Map<String, Message> messageMap = new HashMap<>(); //设置一个队列，用于存储消息，String为群聊名字，Message为消息
    List<Message> messageList = new ArrayList<>();
    @Override
    public String addMessage(Message message) { //每发送一条消息，就添加一条消息，结果三次过滤，最终调用ai总结(往后补充)
        while (count < TRIGGER_THRESHOLD){
            this.messageList.add(message);
            count++;
            System.out.println("当前消息数量：" + count + "条消息，未触发总结");
            return null;
        }
        System.out.println("触发总结");
        count = 0;
        String url = API_URL + "/api/summarize";
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, messageList, Map.class);
            String data = (String) response.getBody().get("data");
            System.out.println("总结结果：" + data);
            this.summaryResult = data;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("请求失败");
        }
        messageList.clear();//清空队列
        return summaryResult;
    }
}
