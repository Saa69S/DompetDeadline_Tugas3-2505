package com.dompetdeadline.model;

public class Task {
    private final int id;
    private final String title, course, dueDate, priority;
    private final boolean completed;

    public Task(int id, String title, String course, String dueDate, String priority, boolean completed) {
        this.id=id; this.title=title; this.course=course; this.dueDate=dueDate;
        this.priority=priority; this.completed=completed;
    }
    public int getId(){ return id; }
    public String getTitle(){ return title; }
    public String getCourse(){ return course; }
    public String getDueDate(){ return dueDate; }
    public String getPriority(){ return priority; }
    public boolean isCompleted(){ return completed; }
    @Override public String toString(){ return title; }
}