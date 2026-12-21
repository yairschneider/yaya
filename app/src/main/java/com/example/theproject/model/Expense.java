package com.example.theproject.model;

import com.google.firebase.firestore.DocumentId;

// [AI] נכתב בעזרת Claude
/** הוצאה בפרויקט. נשמרת ב-Firestore בתוך הפרויקט, באוסף expenses. */
public class Expense {
    public static final String[] CATEGORIES = {"חומרי בנייה", "עובדים", "קבלני משנה", "אחר"};

    @DocumentId
    private String id;
    private String description;
    private double amount;
    private String category;
    private boolean approved;     // הוצאה נספרת בתקציב רק אחרי שמהנדס או לקוח אישרו אותה
    private String createdBy;     // מזהה המשתמש שהוסיף
    private String createdByName;
    private long createdAt;

    public Expense() {
        // בנאי ריק דרוש עבור Firebase
    }

    public Expense(String description, double amount, String category, String createdBy, String createdByName) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.approved = false;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
