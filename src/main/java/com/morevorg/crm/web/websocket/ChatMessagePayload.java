package com.morevorg.crm.web.websocket;

public class ChatMessagePayload {

    private String content;

    public ChatMessagePayload() {
    }

    public ChatMessagePayload(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
