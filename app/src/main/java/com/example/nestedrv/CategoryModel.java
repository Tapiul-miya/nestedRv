package com.example.nestedrv;
import java.util.List;


public class CategoryModel {
    private long id; 
    private String title;
    private String type;
    private List<GroupedWorkModel> groupedWorks;
    String[] workSums; 
    
    public CategoryModel(long id, String title, String type, List<GroupedWorkModel> groupedWorks) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.groupedWorks = groupedWorks;
    }

    public long getId() {
        return id;
    }
    

    public String getTitle() {
        return title;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }

    public List<GroupedWorkModel> getGroupedWorks() {
        return groupedWorks;
    }

    // 🔥 ADD THIS
    public void setGroupedWorks(List<GroupedWorkModel> groupedWorks) {
        this.groupedWorks = groupedWorks;
    }
    
    public void setWorkSums(String[] workSums) {
        this.workSums = workSums;
    }

    public String[] getWorkSums() {
        return workSums;
    }
}
