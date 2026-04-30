package com.example.nestedrv;

public class WorkModel {

    private long id;
    private String date;

    // DB columns (col1 → col12)
    private String col1;
    private String col2;
    private String col3;
    private String col4;
    private String col5;
    private String col6;
    private String col7;
    private String col8;
    private String col9;
    private String col10;
    private String col11;

    // ================= CONSTRUCTOR =================
    public WorkModel(long id, String date,
                     String col1, String col2, String col3, String col4,
                     String col5, String col6, String col7, String col8,
                     String col9, String col10, String col11 ) {

        this.id = id;
        this.date = date;
        this.col1 = col1;
        this.col2 = col2;
        this.col3 = col3;
        this.col4 = col4;
        this.col5 = col5;
        this.col6 = col6;
        this.col7 = col7;
        this.col8 = col8;
        this.col9 = col9;
        this.col10 = col10;
        this.col11 = col11;
        
    }
    
    
    // ===== GETTERS =====
    public long getId() { return id; }
    public String getDate() { return date; }
    public String getCol1() { return col1; }
    public String getCol2() { return col2; }
    public String getCol3() { return col3; }
    public String getCol4() { return col4; }
    public String getCol5() { return col5; }
    public String getCol6() { return col6; }
    public String getCol7() { return col7; }
    public String getCol8() { return col8; }
    public String getCol9() { return col9; }
    public String getCol10() { return col10; }
    public String getCol11() { return col11; }

    // ===== SETTERS (🔥 REQUIRED FOR EDIT) =====
    public void setId(long id) {this.id = id;}
    public void setDate(String date) { this.date = date; }
    public void setCol1(String col1) { this.col1 = col1; }
    public void setCol2(String col2) { this.col2 = col2; }
    public void setCol3(String col3) { this.col3 = col3; }
    public void setCol4(String col4) { this.col4 = col4; }
    public void setCol5(String col5) { this.col5 = col5; }
    public void setCol6(String col6) { this.col6 = col6; }
    public void setCol7(String col7) { this.col7 = col7; }
    public void setCol8(String col8) { this.col8 = col8; }
    public void setCol9(String col9) { this.col9 = col9; }
    public void setCol10(String col10) { this.col10 = col10; }
    public void setCol11(String col11) { this.col11 = col11; }
     
    
    // ================= TITLE BASED GET =================
    public String getByTitle(String title) {
        switch (title) {

            case "Details": return col1;

            // -------- LAND --------
            case "LandStatement": return col3;
            case "Kata": return col4;
            case "Bigha": return col5;
            case "PerBigha": return col6;

            // -------- TRIP --------
            case "Bed": return col2;
            case "TripStatement": return col3;
            case "Trip": return col4;
            case "PerTrip": return col6;
            
            // -------- Hour --------
            case "StartTime": return col2;
            case "StopTime": return col3;
            case "TotalTime": return col4;
            case "PerHour": return col6;

            // -------- Monthely --------
            case "StartDate": return col2;
            case "EndDate": return col3;
            case "TotalDay": return col4;
            case "TotalYMD": return col5;
            case "PerMonth": return col6;
            
            // -------- Contract --------
            case "ContractStatement": return col3;
            case "Amount": return col4;
            
            // -------- Spend&Profit --------
            case "AmountDetails": return col3;
            case "SpendDetails": return col5;
            case "Spend": return col6;
            case "Profit": return col7;
            case "CashoutDetails": return col8;
            case "Cashout": return col9;
            case "Credit": return col10;
            
           // -------- Bill&Payment --------
            case "Name": return col1;
            case "CurrentBill": return col4;
            
            // -------- COMMON --------
            case "BillDetails": return col7;
            case "Bill": return col8;
            case "PaidDetails": return col9;
            case "Paid": return col10;
            case "Due": return col11;
        }
        return "";
    }

    // ================= TITLE BASED SET =================
    public void setByTitle(String title, String value) {

        if (value == null || value.trim().isEmpty())
            value = "";

        switch (title) {

            case "Details": col1 = value; break;

            // -------- LAND --------
            case "LandStatement": col3 = value; break;
            case "Kata": col4 = value; break;
            case "Bigha": col5 = value; break;
            case "PerBigha": col6 = value; break;

            // -------- TRIP --------
            case "Bed": col2 = value; break;
            case "TripStatement": col3 = value; break;
            case "Trip": col4 = value; break;
            case "PerTrip": col6 = value; break;

            // -------- Hour --------
            case "StartTime": col2 = value; break;
            case "StopTime": col3 = value; break;
            case "TotalTime": col4 = value; break;
            case "PerHour": col6 = value; break;
            
            // -------- Monthely --------
            case "StartDate": col2 = value; break;
            case "EndDate": col3 = value; break;
            case "TotalDay": col4 = value; break;
            case "TotalYMD": col5 = value; break;
            case "PerMonth": col6 = value; break;
            
            // -------- Contract --------
            case "ContractStatement": col3 = value; break;
            case "Amount": col4 = value; break;
            
            // -------- Spend&Profit --------
            case "AmountDetails": col3 = value; break;
            case "SpendDetails": col5 = value; break;
            case "Spend": col6 = value; break;
            case "Profit": col7 = value; break;
            case "CashoutDetails": col8 = value; break;
            case "Cashout": col9 = value; break;
            case "Credit": col10 = value; break;
            
           // -------- Bill&Payment --------
            case "Name": col1 = value; break;
            case "CurrentBill": col4 = value; break;
            
            // -------- COMMON --------
            
            case "BillDetails": col7 = value; break;
            case "Bill": col8 = value; break;
            case "PaidDetails": col9 = value; break;
            case "Paid": col10 = value; break;
            case "Due": col11 = value; break;
        }
    }

    // ================= COPY DATA =================
    public void copyFrom(WorkModel w) {
        this.date = w.date;
        this.col1 = w.col1;
        this.col2 = w.col2;
        this.col3 = w.col3;
        this.col4 = w.col4;
        this.col5 = w.col5;
        this.col6 = w.col6;
        this.col7 = w.col7;
        this.col8 = w.col8;
        this.col9 = w.col9;
        this.col10 = w.col10;
        this.col11 = w.col11;
        
    }
}
