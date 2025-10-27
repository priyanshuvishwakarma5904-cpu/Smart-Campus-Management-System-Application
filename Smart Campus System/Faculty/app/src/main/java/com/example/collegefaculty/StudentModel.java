package com.example.collegefaculty;

public class StudentModel {

    String uid;
    String name;
    String email;
    String mno;
    String imageurl;
    String year;
    String branch;
    String gender;

    public StudentModel() {
    }

    public StudentModel(String uid, String name, String email, String mno, String imageurl, String year, String branch, String gender) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.mno = mno;
        this.imageurl = imageurl;
        this.year = year;
        this.branch = branch;
        this.gender = gender;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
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

    public String getMno() {
        return mno;
    }

    public void setMno(String mno) {
        this.mno = mno;
    }

    public String getImageurl() {
        return imageurl;
    }

    public void setImageurl(String imageurl) {
        this.imageurl = imageurl;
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
}