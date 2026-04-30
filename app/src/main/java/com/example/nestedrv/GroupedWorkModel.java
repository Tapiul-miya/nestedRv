package com.example.nestedrv;

import java.util.List;

public class GroupedWorkModel {

    private String date;
    private List<WorkModel> workList;
    
    String[] workSums;


    public GroupedWorkModel(String date, List<WorkModel> workList) {
        this.date = date;
        this.workList = workList;
    }

    public String getDate() {
        return date;
    }

    public List<WorkModel> getWorks() {
        return workList;
    }
    
    public void setGroupedWorkSums(String[] workSums) {
        this.workSums = workSums;
    }

    public String[] getGroupedWorkSums() {
        return workSums;
    }
}
