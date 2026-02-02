package com.qiuguanru.coursenotes.model;

import java.util.List;

public class Note {
    public long id;
    public long courseId;
    public String title;
    public String content;
    public String createdAt;
    public String updatedAt;
    public List<Media> media;
}

