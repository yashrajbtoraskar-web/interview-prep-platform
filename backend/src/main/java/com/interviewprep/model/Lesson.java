package com.interviewprep.model;

import jakarta.persistence.*;

@Entity
@Table(name = "lessons")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private int orderIndex;
    private boolean completed;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;

    public Lesson() {}

    public Lesson(String title, int orderIndex, Course course) {
        this.title = title;
        this.orderIndex = orderIndex;
        this.course = course;
        this.completed = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
}
