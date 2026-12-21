package com.example.theproject.model;

import com.google.firebase.firestore.DocumentId;

// [AI] נכתב בעזרת Claude
/** שלב בנייה (יסודות, שלד, גמר...). נשמר ב-Firestore בתוך הפרויקט, באוסף stages. */
public class Stage {
    public static final String NOT_STARTED = "לא התחיל";
    public static final String IN_PROGRESS = "בביצוע";
    public static final String DONE = "הושלם";

    @DocumentId
    private String id;
    private String name;
    private String status;   // אחד משלושת הסטטוסים למעלה
    private long createdAt;  // לפי זה ממיינים את השלבים

    public Stage() {
        // בנאי ריק דרוש עבור Firebase
    }

    public Stage(String name, long createdAt) {
        this.name = name;
        this.status = NOT_STARTED;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
