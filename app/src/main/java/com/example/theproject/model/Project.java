package com.example.theproject.model;

import com.google.firebase.firestore.DocumentId;

import java.util.ArrayList;
import java.util.List;

// [AI] נכתב בעזרת Claude
/** פרויקט בנייה. נשמר ב-Firestore באוסף projects. */
public class Project {
    @DocumentId
    private String id;
    private String name;
    private String address;
    private double budget;          // התקציב המתוכנן
    private String ownerId;         // הקבלן שפתח את הפרויקט
    private String joinCode;        // קוד בן 6 ספרות להצטרפות של שאר הצוות
    private List<String> memberIds = new ArrayList<>(); // כל חברי הצוות
    private double latitude;        // מיקום האתר במפה (0 = עוד לא נקבע)
    private double longitude;

    public Project() {
        // בנאי ריק דרוש עבור Firebase
    }

    public Project(String name, String address, double budget, String ownerId, String joinCode) {
        this.name = name;
        this.address = address;
        this.budget = budget;
        this.ownerId = ownerId;
        this.joinCode = joinCode;
        this.memberIds.add(ownerId);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getJoinCode() { return joinCode; }
    public void setJoinCode(String joinCode) { this.joinCode = joinCode; }

    public List<String> getMemberIds() { return memberIds; }
    public void setMemberIds(List<String> memberIds) { this.memberIds = memberIds; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}
