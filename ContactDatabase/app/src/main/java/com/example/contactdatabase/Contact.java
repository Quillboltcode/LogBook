package com.example.contactdatabase;
public class Contact {
    private int id;
    private String name;
    private String dob; // Store as "yyyy-MM-dd"
    private String email;
    private String imagePath;

    public Contact() {
        this.id = 0;
        this.name = "";
        this.dob = "";
        this.email = "";
    }

    public Contact(int id, String name, String dob, String email, String imagePath) {
        // Default constructor
        this.id = id;
        this.name = name;
        this.dob = dob;
        this.email = email;
        this.imagePath = imagePath;
    }
    // Constructor without ImagePath
    public Contact(int id,String name, String dob, String email) {
        this.id = id;
        this.name = name;
        this.dob = dob;
        this.email = email;
    }



    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
