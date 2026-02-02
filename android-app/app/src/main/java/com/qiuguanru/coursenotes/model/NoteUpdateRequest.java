package com.qiuguanru.coursenotes.model;

public class NoteUpdateRequest {
    public String title;
    public String content;

    public NoteUpdateRequest(String title, String content) {
        this.title = title;
        this.content = content;
    }
}

