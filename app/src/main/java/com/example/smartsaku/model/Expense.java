package com.example.smartsaku.model;

public class Expense {
    String id;
    double amount;
    String category;
    String date;

    public Expense(String id, double amount, String category, String date) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
}