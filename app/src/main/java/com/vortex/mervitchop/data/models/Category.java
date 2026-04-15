package com.vortex.mervitchop.data.models;

import com.google.firebase.firestore.DocumentId;

public class Category {
    @DocumentId
    public String id;
    public String name;
    public String icon;
    public int sortOrder;
    public boolean active = true;

    public Category() {
    }

    public Category(String id, String name, String icon) {
        this.id = id;
        this.name = name;
        this.icon = icon;
    }
}