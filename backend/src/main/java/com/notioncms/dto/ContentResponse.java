package com.notioncms.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ContentResponse {
    private String id;
    private String title;
    private String content;
    private List<String> visibility;
    private String status;
    private List<String> tags;
    private LocalDateTime createdTime;
    private LocalDateTime lastEditedTime;
    private String url;

    public ContentResponse() {
    }

    public ContentResponse(String id, String title, String content, List<String> visibility, String status, List<String> tags, LocalDateTime createdTime, LocalDateTime lastEditedTime, String url) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.visibility = visibility;
        this.status = status;
        this.tags = tags;
        this.createdTime = createdTime;
        this.lastEditedTime = lastEditedTime;
        this.url = url;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getVisibility() {
        return visibility;
    }

    public void setVisibility(List<String> visibility) {
        this.visibility = visibility;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getLastEditedTime() {
        return lastEditedTime;
    }

    public void setLastEditedTime(LocalDateTime lastEditedTime) {
        this.lastEditedTime = lastEditedTime;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id;
        private String title;
        private String content;
        private List<String> visibility;
        private String status;
        private List<String> tags;
        private LocalDateTime createdTime;
        private LocalDateTime lastEditedTime;
        private String url;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder visibility(List<String> visibility) {
            this.visibility = visibility;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder tags(List<String> tags) {
            this.tags = tags;
            return this;
        }

        public Builder createdTime(LocalDateTime createdTime) {
            this.createdTime = createdTime;
            return this;
        }

        public Builder lastEditedTime(LocalDateTime lastEditedTime) {
            this.lastEditedTime = lastEditedTime;
            return this;
        }

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public ContentResponse build() {
            return new ContentResponse(id, title, content, visibility, status, tags, createdTime, lastEditedTime, url);
        }
    }
}
