package com.example.androidlabs;

public class TodoItem {

    long id;          // 🔥 database ID
    String text;
    boolean isUrgent;

    public TodoItem(long id, String text, boolean isUrgent) {
        this.id = id;
        this.text = text;
        this.isUrgent = isUrgent;
    }
}