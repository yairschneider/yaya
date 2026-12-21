package com.example.theproject.model;

import com.google.firebase.firestore.DocumentId;

// [AI] נכתב בעזרת Claude
/** משתמש באפליקציה. נשמר ב-Firestore באוסף users. התפקיד קובע מה מותר לו לעשות. */
public class User {
    public static final String CONTRACTOR = "קבלן";
    public static final String ENGINEER = "מהנדס";
    public static final String CLIENT = "לקוח";

    @DocumentId
    private String id; // המזהה של המשתמש ב-Firebase (לא נשמר כשדה, זה שם המסמך)
    private String name;
    private String email;
    private String phone;
    private String role;

    public User() {
        // בנאי ריק דרוש עבור Firebase
    }

    public User(String name, String email, String phone, String role) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    // ---- הרשאות לפי תפקיד ----

    /** רק קבלן פותח פרויקט חדש. */
    public boolean canCreateProject() {
        return CONTRACTOR.equals(role);
    }

    /** קבלן ומהנדס מעדכנים שלבי בנייה. */
    public boolean canEditStages() {
        return CONTRACTOR.equals(role) || ENGINEER.equals(role);
    }

    /** רק קבלן מוסיף הוצאות. */
    public boolean canAddExpense() {
        return CONTRACTOR.equals(role);
    }

    /** מהנדס ולקוח מאשרים הוצאות. */
    public boolean canApproveExpense() {
        return ENGINEER.equals(role) || CLIENT.equals(role);
    }

    /** קבלן ומהנדס משנים את מיקום האתר ומוסיפים מסמכים. */
    public boolean canEditSite() {
        return CONTRACTOR.equals(role) || ENGINEER.equals(role);
    }
}
