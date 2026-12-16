package in.social.blogApp.entity;

import jakarta.persistence.Entity;

import java.time.Instant;

public class PostTags {
    private int post_id;
    private int tag_id;
    private Instant created_at;
    private Instant update_at;

    public int getPost_id() {
        return post_id;
    }

    public void setPost_id(int post_id) {
        this.post_id = post_id;
    }

    public int getTag_id() {
        return tag_id;
    }

    public void setTag_id(int tag_id) {
        this.tag_id = tag_id;
    }

    public Instant getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Instant created_at) {
        this.created_at = created_at;
    }

    public Instant getUpdate_at() {
        return update_at;
    }

    public void setUpdate_at(Instant update_at) {
        this.update_at = update_at;
    }
}
