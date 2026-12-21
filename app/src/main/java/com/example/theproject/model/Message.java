package com.example.theproject.model;

// [AI] נכתב בעזרת Claude
/** הודעה לצוות. נשמרת ב-Firestore בתוך הפרויקט, באוסף messages. */
public class Message {
    private String text;
    private String authorName;
    private String authorRole;
    private long time;

    public Message() {
        // בנאי ריק דרוש עבור Firebase
    }

    public Message(String text, String authorName, String authorRole) {
        this.text = text;
        this.authorName = authorName;
        this.authorRole = authorRole;
        this.time = System.currentTimeMillis();
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorRole() { return authorRole; }
    public void setAuthorRole(String authorRole) { this.authorRole = authorRole; }

    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
}
