package com.pankaj.todoapp.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;


import java.util.Date;

@Entity
@Table(name = "user_todos")
public class UserToDo {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    String title;
    String description;
    @JsonBackReference
    @ManyToOne
    private User user;

    private boolean completed = false;      // ✅ task done or not
    private String priority = "MEDIUM";     // ✅ HIGH / MEDIUM / LOW

    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt = new Date();    // ✅ when created

    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;                 // ✅ when last updated

    @Temporal(TemporalType.DATE)
    private Date dueDate;                   // ✅ optional deadline

    private String category;                // ✅ like "Work", "Personal", etc.

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }


}
