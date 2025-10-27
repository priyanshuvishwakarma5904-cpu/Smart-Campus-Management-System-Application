package com.example.collegefaculty;

public class TeacherModel {
    private String name;
    private String email;
    private String mobileNumber;
    private String imageUrl;
    private String year;
    private String branch;
    private String gender;
    private String teacherId;

    public TeacherModel() {
        // Required empty constructor for Firebase
    }

    public TeacherModel(String name, String email, String mobileNumber, String imageUrl, String year,
                        String branch, String gender, String teacherId) {
        this.name = name;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.imageUrl = imageUrl;
        this.year = year;
        this.branch = branch;
        this.gender = gender;
        this.teacherId = teacherId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }
}
