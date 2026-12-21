package com.example.theproject.model;

import com.google.firebase.firestore.DocumentId;

// [AI] נכתב בעזרת Claude
/**
 * מסמך חשוב של האתר (היתר בנייה, תוכנית, חוזה). נשמר ב-Firestore בתוך הפרויקט, באוסף documents.
 * שומרים שם וקישור (למשל לקובץ ב-Google Drive), ולחיצה פותחת את הקישור.
 */
public class SiteDocument {
    @DocumentId
    private String id;
    private String name;
    private String link;
    private String addedBy;

    public SiteDocument() {
        // בנאי ריק דרוש עבור Firebase
    }

    public SiteDocument(String name, String link, String addedBy) {
        this.name = name;
        this.link = link;
        this.addedBy = addedBy;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public String getAddedBy() { return addedBy; }
    public void setAddedBy(String addedBy) { this.addedBy = addedBy; }
}
