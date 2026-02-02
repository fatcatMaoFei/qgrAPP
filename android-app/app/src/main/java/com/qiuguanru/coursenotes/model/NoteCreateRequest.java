package com.qiuguanru.coursenotes.model;

public class NoteCreateRequest {
    public String title;
    public String content;

    public NoteCreateRequest(String title, String content) {
        this.title = title;
        this.content = content;
    }
}

