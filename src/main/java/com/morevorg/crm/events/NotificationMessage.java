package com.morevorg.crm.events;

public class NotificationMessage {

    private String type;
    private String message;
    private Long taskId;
    private Long clientId;

    public NotificationMessage() {
    }

    public NotificationMessage(String type, String message, Long taskId, Long clientId) {
        this.type = type;
        this.message = message;
        this.taskId = taskId;
        this.clientId = clientId;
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

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }
}
