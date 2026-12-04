package com.expense.tracker;
public class Expense {
    private int id;
    private String date, type, category, description;
    private double amount;
    public Expense(int id, String date, String type, String category, String description, double amount) {
        this.id=id; this.date=date; this.type=type; this.category=category; this.description=description; this.amount=amount;
    }
    public int getId(){return id;} public String getDate(){return date;}
    public String getType(){return type;} public String getCategory(){return category;}
    public String getDescription(){return description;} public double getAmount(){return amount;}
}
