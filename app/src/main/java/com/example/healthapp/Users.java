package com.example.healthapp;

public class Users {
    String Name, Email, Password;

    public Users() {
    }

    public Users(String email, String password, String name) {
        Email = email;
        Password = password;
        Name = name;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public String getPassword() {
        return Password;
    }

    public void setPassword(String password) {
        Password = password;
    }
}
