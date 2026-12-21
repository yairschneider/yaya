package com.example.theproject.model;

import com.google.firebase.firestore.DocumentId;

// [AI] נכתב בעזרת Claude
/**
 * דיווח חזותי מהשטח. נשמר ב-Firestore בתוך הפרויקט, באוסף photos.
 * התמונה עצמה נשמרת כטקסט (Base64) בתוך המסמך, כי Firebase Storage דורש תוכנית בתשלום.
 */
public class Photo {
    @DocumentId
    private String id;
    private String caption;
    private String image;        // התמונה בפורמט Base64
    private String uploaderId;
    private String uploaderName;
    private long time;

    public Photo() {
        // בנאי ריק דרוש עבור Firebase
    }

    public Photo(String caption, String image, String uploaderId, String uploaderName) {
        this.caption = caption;
        this.image = image;
        this.uploaderId = uploaderId;
        this.uploaderName = uploaderName;
        this.time = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getUploaderId() { return uploaderId; }
    public void setUploaderId(String uploaderId) { this.uploaderId = uploaderId; }

    public String getUploaderName() { return uploaderName; }
    public void setUploaderName(String uploaderName) { this.uploaderName = uploaderName; }

    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
}
