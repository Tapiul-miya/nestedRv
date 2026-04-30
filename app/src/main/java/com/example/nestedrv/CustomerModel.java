package com.example.nestedrv;

import java.util.List;

public class CustomerModel {

    private long id;
    
    int adapterPosition;
    
    private String name;
    private String mobile;
    private String address;
    private List<CategoryModel> categories;
    private double[] workSums;

    public CustomerModel(long id, String name, String mobile, String address, List<CategoryModel> categories) {
        this.id = id;
        this.name = name;
        this.mobile = mobile;
        this.address = address;
        this.categories = categories;
    }
    
    
   

    public void setAdapterPosition(int pos) {
    this.adapterPosition = pos;
    }

    public int getAdapterPosition() {
    return adapterPosition;
    }


    // -------- GETTERS --------
    public long getId() { return id; }
    public String getName() { return name; }
    public String getMobile() { return mobile; }
    public String getAddress() { return address; }
    public List<CategoryModel> getCategories() { return categories; }
    public double[] getWorkSums() { return workSums; }

    // -------- SETTERS (FIXED) --------
    public void setName(String name) {
        this.name = name;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCategories(List<CategoryModel> categories) {
        this.categories = categories;
    }

    public void setWorkSums(double[] workSums) {
        this.workSums = workSums;
    }
}
