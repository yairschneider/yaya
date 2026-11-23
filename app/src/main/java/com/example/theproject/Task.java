package com.example.theproject;

import java.util.Date;

public class Task {
    private String taskId;
    private String taskName;
    private String status;
    private Date dueDate;
    private User responsibleParty;

    // תוספת עבור דרישת AlarmManager + Notification
    private long reminderTime;

    public Task() {
    }

    public Task(String taskId, String taskName, String status, Date dueDate, User responsibleParty, long reminderTime) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.status = status;
        this.dueDate = dueDate;
        this.responsibleParty = responsibleParty;
        this.reminderTime = reminderTime;
    }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public User getResponsibleParty() { return responsibleParty; }
    public void setResponsibleParty(User responsibleParty) { this.responsibleParty = responsibleParty; }

    public long getReminderTime() { return reminderTime; }
    public void setReminderTime(long reminderTime) { this.reminderTime = reminderTime; }
}