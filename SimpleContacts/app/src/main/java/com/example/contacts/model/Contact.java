package com.example.contacts.model;

public class Contact {
    private int id;
    private String name;
    private String phone;
    private String email;
    private String hobbies;

    public Contact() {
    }

    public Contact(String name, String phone, String email, String hobbies) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.hobbies = hobbies;
    }

    public Contact(int id, String name, String phone, String email, String hobbies) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.hobbies = hobbies;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHobbies() {
        return hobbies;
    }

    public void setHobbies(String hobbies) {
        this.hobbies = hobbies;
    }

    @Override
    public String toString() {
        return "Contact{id=" + id + ", name='" + name + "', phone='" + phone
                + "', email='" + email + "', hobbies='" + hobbies + "'}";
    }
}
