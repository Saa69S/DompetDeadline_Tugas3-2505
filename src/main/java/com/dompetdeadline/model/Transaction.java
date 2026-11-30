package com.dompetdeadline.model;

public class Transaction {
    private final int id, categoryId;
    private final String date, category, type, taskTitle, note;
    private final long amount;
    private final Integer taskId;

    public Transaction(int id, String date, long amount, int categoryId, String category,
                       String type, Integer taskId, String taskTitle, String note) {
        this.id=id; this.date=date; this.amount=amount; this.categoryId=categoryId;
        this.category=category; this.type=type; this.taskId=taskId;
        this.taskTitle=taskTitle; this.note=note;
    }
    public int getId(){return id;} public String getDate(){return date;}
    public long getAmount(){return amount;} public int getCategoryId(){return categoryId;}
    public String getCategory(){return category;} public String getType(){return type;}
    public Integer getTaskId(){return taskId;} public String getTaskTitle(){return taskTitle;}
    public String getNote(){return note;}
}
