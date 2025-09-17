package com.tcmarket.websocket.dto;

public class ResponseMessageNotification {
    private String type;
    private String message;
    private String content;


    public ResponseMessageNotification() {
    }

    public ResponseMessageNotification(String content) {
        this.content = content;
    }

    public ResponseMessageNotification(String type, String message, String content) {
        this.type = type;
        this.message = message;
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ResponseMessageNotification{" +
                "type='" + type + '\'' +
                ", message='" + message + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}
