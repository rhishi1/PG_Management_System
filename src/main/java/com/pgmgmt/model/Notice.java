package com.pgmgmt.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Notice entity representing notices posted by admin
 */
public class Notice {
    private int noticeId;
    private String title;
    private String content;
    private LocalDate datePosted;
    private boolean isActive;
    private LocalDateTime createdDate;
    
    // Constructors
    public Notice() {}
    
    public Notice(String title, String content, LocalDate datePosted) {
        this.title = title;
        this.content = content;
        this.datePosted = datePosted;
        this.isActive = true;
    }
    
    // Getters and Setters
    public int getNoticeId() { return noticeId; }
    public void setNoticeId(int noticeId) { this.noticeId = noticeId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public LocalDate getDatePosted() { return datePosted; }
    public void setDatePosted(LocalDate datePosted) { this.datePosted = datePosted; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
    
    @Override
    public String toString() {
        return String.format("Notice{id=%d, title='%s', date=%s, active=%s}", 
                           noticeId, title, datePosted, isActive);
    }
}
