package com.example.eventmanageradmin;

public class Event {
    private long id;
    private String name;
    private String date;
    private String location;
    private String organiser;
    private String type;
    private String status;
    private String description;
    private String email;
    private String phone;

    public Event(long id, String name, String date, String location, String organiser,
                 String type, String status, String description, String email, String phone) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
        this.description = description;
        this.email = email;
        this.phone = phone;
    }

    // Getter methods
    public long getId() { return id; }
    public String getName() { return name; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public String getOrganiser() { return organiser; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public String getDescription() { return description; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}