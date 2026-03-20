package com.example.sprintproject.model;

public class UserModel {
    private String name;
    private String birthDate;
    private String contactInfo;

    public UserModel() { }

    public String getName() {
        return name;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getContactInfo() {
        return  contactInfo;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
}
