package com.example.schotonaymnom;

public class Request {
    private int id;
    private String type;
    private String clientName;
    private String carModel;
    private String color;
    private String description;
    private String date;
    private String time;
    private String status;
    private double cost;

    // Конструкторы
    public Request() {}

    public Request(String type, String clientName, String carModel, String color,
                   String description, String date, String time, double cost) {
        this.type = type;
        this.clientName = clientName;
        this.carModel = carModel;
        this.color = color;
        this.description = description;
        this.date = date;
        this.time = time;
        this.status = DatabaseHelper.STATUS_IN_PROGRESS;
        this.cost = cost;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getCarModel() { return carModel; }
    public void setCarModel(String carModel) { this.carModel = carModel; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
}