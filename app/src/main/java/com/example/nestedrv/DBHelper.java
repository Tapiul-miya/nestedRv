package com.example.nestedrv;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import android.widget.Toast;
import java.util.*;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "hisab.db";
    private static final int DB_VERSION = 10;

   Context context;
    
    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
    }

    // =====================================================
    // CREATE TABLES
    // =====================================================
    @Override
    public void onCreate(SQLiteDatabase db) {
        
        db.execSQL("CREATE TABLE customer (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "mobile TEXT," +
                "address TEXT," +
                "bill REAL DEFAULT 0," + 
                "paid REAL DEFAULT 0," +
                "due REAL DEFAULT 0)");

        db.execSQL("CREATE TABLE category (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "customer_id INTEGER," +
                "title TEXT," +
                "type TEXT)");

        db.execSQL("CREATE TABLE work (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "category_id INTEGER," +
                "date TEXT," +
                "col1 TEXT,col2 TEXT,col3 TEXT,quantity REAL DEFAULT 0,col5 TEXT," +
                "col6 TEXT,col7 TEXT,bill REAL DEFAULT 0,col9 TEXT,paid REAL DEFAULT 0,due REAL DEFAULT 0)");
                
        db.execSQL(
    "CREATE TABLE work_spend_profit (" +
    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
    "category_id INTEGER," +
    "date TEXT," +
    "amountDts TEXT," +
    "amount REAL DEFAULT 0," +
    "spendDts TEXT," +
    "spend REAL DEFAULT 0," +
    "profit REAL DEFAULT 0," +
    "cashoutDts TEXT," +
    "cashout REAL DEFAULT 0," +
    "credit REAL DEFAULT 0" +
    ")"
    );


    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS customer");
        db.execSQL("DROP TABLE IF EXISTS category");
        db.execSQL("DROP TABLE IF EXISTS work");
        db.execSQL("DROP TABLE IF EXISTS work_spend_profit");

        onCreate(db);
    }

    // =====================================================
    // INSERT METHODS
    // =====================================================
    public long insertCustomer(String name, String mobile, String address) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("mobile", mobile);
        cv.put("address", address);
        return getWritableDatabase().insert("customer", null, cv);
    }
    
    public int updateCustomer(CustomerModel customer) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues cv = new ContentValues();
    cv.put("name", customer.getName());
    cv.put("mobile", customer.getMobile());
    cv.put("address", customer.getAddress());

    int rows = db.update(
            "customer",
            cv,
            "id = ?",
            new String[]{ String.valueOf(customer.getId()) }
    );
    db.close();
    return rows;
    }
  
    public void deleteCustomer(long customerId) {
    SQLiteDatabase db = getWritableDatabase();
    // 🔥 First delete work
    db.execSQL(
            "DELETE FROM work WHERE category_id IN " +
            "(SELECT id FROM category WHERE customer_id = ?)",
            new Object[]{ customerId }
    );
    // 🔥 Then delete category
    db.delete(
            "category",
            "customer_id = ?",
            new String[]{ String.valueOf(customerId) }
    );
    // 🔥 Finally delete customer
    db.delete(
            "customer",
            "id = ?",
            new String[]{ String.valueOf(customerId) }
    );
    db.close();
    }

    
    

   public void updateCustomerFinancials(long id, double bill, double paid, double due) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues cv = new ContentValues();
    cv.put("bill", bill);
    cv.put("paid", paid);
    cv.put("due", due);

    db.update(
            "customer",
            cv,
            "id = ?",
            new String[]{ String.valueOf(id) }
    );
    
    db.close();
   }

    
    
    
    
    
   private double toDouble(String v) {
    if (v == null || v.trim().isEmpty()) return 0;
    try {
        return Double.parseDouble(v);
    } catch (Exception e) {
        return 0;
    }
   }

    
     

    
    
    
    public long insertCategory(long customerId, String title, String type) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("customer_id", customerId);
        cv.put("title", title);
        cv.put("type", type);
        long catId = db.insert("category", null, cv);
        
        return catId;
    }

   public int updateCategoryType(long categoryId, String newType) {

    SQLiteDatabase db = getWritableDatabase();

    ContentValues cv = new ContentValues();
    cv.put("type", newType);

    int rows = db.update(
            "category",
            cv,
            "id = ?",
            new String[]{ String.valueOf(categoryId) }
    );

    db.close();
    return rows;
   }

    
   public void deleteCategoryWithWork(long categoryId) {

    SQLiteDatabase db = getWritableDatabase();

    // 🔥 First delete work under this category
    db.delete(
            "work",
            "category_id = ?",
            new String[]{ String.valueOf(categoryId) }
    );

    // 🔥 Then delete category
    db.delete(
            "category",
            "id = ?",
            new String[]{ String.valueOf(categoryId) }
    );

    db.close();
   }

    
    
    
    
    
    
    
    
   public List<String> getCustomerCategoryTitles(long customerId) {

    List<String> list = new ArrayList<>();
    SQLiteDatabase db = getReadableDatabase();

    Cursor c = db.rawQuery(
            "SELECT title FROM category WHERE customer_id=?",
            new String[]{String.valueOf(customerId)}
    );

    while (c.moveToNext()) {
        list.add(
                c.getString(
                        c.getColumnIndexOrThrow("title")
                )
        );
    }

    c.close();
    return list;
  }


    
    
   public long insertWork2(long categoryId, WorkModel w) {

    SQLiteDatabase db = getWritableDatabase();
    ContentValues cv = new ContentValues();

    cv.put("category_id", categoryId);
    cv.put("date", w.getDate());
    cv.put("amountDts", w.getCol3());              
    cv.put("amount", toDouble(w.getCol4()));       

    cv.put("spendDts", w.getCol5());              
    cv.put("spend", toDouble(w.getCol6()));      

    cv.put("profit", toDouble(w.getCol7()));

    cv.put("cashoutDts", w.getCol8());
    cv.put("cashout", toDouble(w.getCol9()));

    cv.put("credit", toDouble(w.getCol10()));

    long id = db.insert("work_spend_profit", null, cv);
    db.close();
    return id;
   }

    
   public void updateWork2(long id, WorkModel w) {

    SQLiteDatabase db = getWritableDatabase();
    ContentValues cv = new ContentValues();

    cv.put("date", w.getDate());
        
    cv.put("amountDts", w.getCol3());              
    cv.put("amount", w.getCol4());       

    cv.put("spendDts", w.getCol5());              
    cv.put("spend", w.getCol6());      

    cv.put("profit", w.getCol7());

    cv.put("cashoutDts", w.getCol8());
    cv.put("cashout", w.getCol9());

    cv.put("credit", w.getCol10());

    db.update(
            "work_spend_profit",
            cv,
            "id=?",
            new String[]{String.valueOf(id)}
    );
   }

    
    
   public void deleteWork2(long id) {
    SQLiteDatabase db = getWritableDatabase();
    db.delete(
            "work_spend_profit",
            "id=?",
            new String[]{String.valueOf(id)}
    );
   }

    
    
   public long insertWork(long categoryId, WorkModel w) {

    SQLiteDatabase db = getWritableDatabase();
    ContentValues cv = new ContentValues();

    cv.put("category_id", categoryId);
    cv.put("date", w.getDate());

    cv.put("col1", w.getCol1());
    cv.put("col2", w.getCol2());
    cv.put("col3", w.getCol3());

    // 🔥 REAL column
    cv.put("quantity", toDouble(w.getCol4()));

    cv.put("col5", w.getCol5());
    cv.put("col6", w.getCol6());
    cv.put("col7", w.getCol7());

    // 🔥 REAL column
    cv.put("bill", toDouble(w.getCol8()));

    cv.put("col9", w.getCol9());

    // 🔥 REAL columns
    cv.put("paid", toDouble(w.getCol10()));
    cv.put("due", toDouble(w.getCol11()));

    return db.insert("work", null, cv);
 }

    
   public int updateWork(long workId, WorkModel w) {
    SQLiteDatabase db = getWritableDatabase();

    ContentValues cv = new ContentValues();
    cv.put("date", w.getDate());
    cv.put("col1", w.getCol1());
    cv.put("col2", w.getCol2());
    cv.put("col3", w.getCol3());
    cv.put("quantity", w.getCol4());
    cv.put("col5", w.getCol5());
    cv.put("col6", w.getCol6());
    cv.put("col7", w.getCol7());
    cv.put("bill", w.getCol8());
    cv.put("col9", w.getCol9());
    cv.put("paid", w.getCol10());
    cv.put("due", w.getCol11());

    return db.update(
            "work",
            cv,
            "id=?",
            new String[]{String.valueOf(workId)}
    );
  }

   public void deleteWork(long workId) {
    SQLiteDatabase db = this.getWritableDatabase();
    db.delete(
            "work",          // table name
            "id = ?",        // where clause
            new String[]{ String.valueOf(workId) }
    );
    db.close();
   }

    
    
    
    
    

    // =====================================================
    // CHECK EMPTY
    // =====================================================
    public boolean isEmpty() {
        Cursor c = getReadableDatabase()
                .rawQuery("SELECT id FROM customer LIMIT 1", null);
        boolean empty = !c.moveToFirst();
        c.close();
        return empty;
    }

    
   public List<String> getAllCustomerNames() {
    List<String> names = new ArrayList<>();
    SQLiteDatabase db = this.getReadableDatabase();
    
    // DISTINCT डुप्लिकेट नामों को हटा देता है
    Cursor cursor = db.rawQuery("SELECT DISTINCT name FROM customer", null);

    if (cursor.moveToFirst()) {
        do {
            names.add(cursor.getString(0));
        } while (cursor.moveToNext());
    }
    cursor.close();
    return names;
    }
   public List<String> getAllCustomerAddresses() {
    List<String> addresses = new ArrayList<>();
    SQLiteDatabase db = this.getReadableDatabase();
    
    // DISTINCT उपयोग करें ताकि एक एड्रेस बार-बार न दिखे
    Cursor cursor = db.rawQuery("SELECT DISTINCT address FROM customer WHERE address IS NOT NULL AND address != ''", null);

    if (cursor.moveToFirst()) {
        do {
            addresses.add(cursor.getString(0));
        } while (cursor.moveToNext());
    }
    cursor.close();
    return addresses;
   }


    
    
    
    // =====================================================
    // FETCH ALL DATA (FULL TREE)
    // =====================================================
    
   public List<CustomerModel> getAllCustomersWithData(String search, String colName, String order) {

    List<CustomerModel> customers = new ArrayList<>();
    SQLiteDatabase db = getReadableDatabase();

    // 🔥 PRE-FETCH SUMS
    Map<Long, double[]> sumMap = getCustomerWorkSums();
    Map<Long, String[]> categorySumMap = getCategoryWorkSums();
    Map<String, String[]> dateSumMap = getDateWiseWorkSums();

    List<String> allowedCols = Arrays.asList("id", "bill", "paid", "due");
    String finalCol = allowedCols.contains(colName) ? colName : "id";
    String finalOrder = (order != null && order.equalsIgnoreCase("ASC")) ? "ASC" : "DESC";

    Cursor cCust;

    if (search == null || search.trim().isEmpty()) {
        cCust = db.rawQuery(
                "SELECT * FROM customer ORDER BY " + finalCol + " " + finalOrder,
                null
        );
    } else {
        cCust = db.rawQuery(
                "SELECT * FROM customer WHERE name LIKE ? OR address LIKE ? ORDER BY " + finalCol + " " + finalOrder,
                new String[]{"%" + search + "%", "%" + search + "%"}
        );
    }

    while (cCust.moveToNext()) {

        long custId = cCust.getLong(cCust.getColumnIndexOrThrow("id"));
        String custName = cCust.getString(cCust.getColumnIndexOrThrow("name"));
        String custMobile = cCust.getString(cCust.getColumnIndexOrThrow("mobile"));
        String custAddress = cCust.getString(cCust.getColumnIndexOrThrow("address"));

        List<CategoryModel> categories = new ArrayList<>();

        Cursor cCat = db.rawQuery(
                "SELECT * FROM category WHERE customer_id=?",
                new String[]{String.valueOf(custId)}
        );

        while (cCat.moveToNext()) {

            long catId = cCat.getLong(cCat.getColumnIndexOrThrow("id"));
            String title = cCat.getString(cCat.getColumnIndexOrThrow("title"));
            String type = cCat.getString(cCat.getColumnIndexOrThrow("type"));

            Map<String, List<WorkModel>> map = new LinkedHashMap<>();

            // ================= NORMAL WORK =================
            if (!"Spend_Profit Hisab".equals(title)) {

                Cursor cW = db.rawQuery(
                "SELECT * FROM work WHERE category_id=? ORDER BY date DESC",
                 new String[]{String.valueOf(catId)}
                );
                while (cW.moveToNext()) {
                    WorkModel w = new WorkModel(
                            cW.getLong(cW.getColumnIndexOrThrow("id")),
                            cW.getString(cW.getColumnIndexOrThrow("date")),
                            cW.getString(cW.getColumnIndexOrThrow("col1")),
                            cW.getString(cW.getColumnIndexOrThrow("col2")),
                            cW.getString(cW.getColumnIndexOrThrow("col3")),
                            cW.getString(cW.getColumnIndexOrThrow("quantity")),
                            cW.getString(cW.getColumnIndexOrThrow("col5")),
                            cW.getString(cW.getColumnIndexOrThrow("col6")),
                            cW.getString(cW.getColumnIndexOrThrow("col7")),
                            cW.getString(cW.getColumnIndexOrThrow("bill")),
                            cW.getString(cW.getColumnIndexOrThrow("col9")),
                            cW.getString(cW.getColumnIndexOrThrow("paid")),
                            cW.getString(cW.getColumnIndexOrThrow("due"))
                    );

                    if (!map.containsKey(w.getDate())) {
                        map.put(w.getDate(), new ArrayList<>());
                    }
                    map.get(w.getDate()).add(w);
                }
                cW.close();

            }
            // ================= SPEND PROFIT WORK =================
            else {

                Cursor cW2 = db.rawQuery(
                        "SELECT * FROM work_spend_profit WHERE category_id=? ORDER BY amountDts",
                        new String[]{String.valueOf(catId)}
                );

                while (cW2.moveToNext()) {

                    // 🔥 Spend_Profit ko WorkModel me adapt kiya
                    WorkModel w = new WorkModel(
                            cW2.getLong(cW2.getColumnIndexOrThrow("id")),
                            cW2.getString(cW2.getColumnIndexOrThrow("date")),
                            "", 
                            "", 
                            cW2.getString(cW2.getColumnIndexOrThrow("amountDts")),
                            String.valueOf(cW2.getDouble(cW2.getColumnIndexOrThrow("amount"))),
                            cW2.getString(cW2.getColumnIndexOrThrow("spendDts")),
                            String.valueOf(cW2.getDouble(cW2.getColumnIndexOrThrow("spend"))),
                            String.valueOf(cW2.getDouble(cW2.getColumnIndexOrThrow("profit"))),
                            cW2.getString(cW2.getColumnIndexOrThrow("cashoutDts")),
                            String.valueOf(cW2.getDouble(cW2.getColumnIndexOrThrow("cashout"))),
                            String.valueOf(cW2.getDouble(cW2.getColumnIndexOrThrow("credit"))),
                            ""
                    );

                    if (!map.containsKey(w.getDate())) {
                        map.put(w.getDate(), new ArrayList<>());
                    }
                    map.get(w.getDate()).add(w);
                }
                cW2.close();
            }

            // ================= GROUPING =================
            List<GroupedWorkModel> grouped = new ArrayList<>();
            for (String date : map.keySet()) {
                GroupedWorkModel g = new GroupedWorkModel(date, map.get(date));
                String key = catId + "|" + date;
                String[] ds = dateSumMap.get(key);
                g.setGroupedWorkSums(ds != null ? ds : new String[]{"0", "0", "0", "0"});
                grouped.add(g);
            }

            CategoryModel category = new CategoryModel(catId, title, type, grouped);
            String[] catSum = categorySumMap.get(catId);
            category.setWorkSums(catSum != null ? catSum : new String[]{"0", "0", "0", "0"});
            categories.add(category);
        }

        cCat.close();

        CustomerModel customer =
                new CustomerModel(custId, custName, custMobile, custAddress, categories);

        double[] custSum = sumMap.get(custId);
        customer.setWorkSums(custSum != null ? custSum : new double[]{0.0, 0.0, 0.0});

        customers.add(customer);
    }

    cCust.close();
    return customers;
  }

   
    
    
    
    
   
    
   public String[] getAllCustomerGrandTotal(String search) {
    SQLiteDatabase db = getReadableDatabase();
    String sql;
    String[] args = null;

    if (search == null || search.trim().isEmpty()) {
        // 🔥 Seedha customer table se sum nikalein
        sql = "SELECT IFNULL(SUM(bill),0), IFNULL(SUM(paid),0), IFNULL(SUM(due),0) FROM customer";
    } else {
        // 🔥 Search hone par bhi JOIN ki zaroorat nahi, customer table hi kaafi hai
        sql = "SELECT IFNULL(SUM(bill),0), IFNULL(SUM(paid),0), IFNULL(SUM(due),0) " +
              "FROM customer " +
              "WHERE name LIKE ? OR address LIKE ?";

        args = new String[]{ "%" + search + "%", "%" + search + "%" };
    }

    Cursor c = db.rawQuery(sql, args);

    String bill = "Bill 0.0";
    String paid = "Paid 0.0";
    String due  = "Due 0.0";

    if (c.moveToFirst()) {
        bill = "Bill" + c.getDouble(0);
        paid = "Paid" + c.getDouble(1);
        due  = "Due"  + c.getDouble(2);
    }

    c.close();
    return new String[]{ bill, paid, due };
  }

    
    
    
   public void setCategorySum(CategoryModel category) {
    Map<Long, String[]> categorySumMap = getCategoryWorkSums();
    String[] sums = categorySumMap.get(category.getId());
    category.setWorkSums( sums != null ? sums : new String[]{"0","0","0","0"});
   }
    
   public void setDateWorkSum(CategoryModel category) {
    Map<String, String[]> dateSumMap = getDateWiseWorkSums();
    for (GroupedWorkModel g : category.getGroupedWorks()) {
        String date = g.getDate();
        String key = category.getId() + "|" + date;
        String[] ds = dateSumMap.get(key);
        g.setGroupedWorkSums(
        ds != null ? ds : new String[]{"0","0","0","0"}
        );
    }
   }
    
   
    public void setCustomerSum(CustomerModel customer) {
    Map<Long, double[]> sumMap = getCustomerWorkSums();
    
    // 🔥 GET CUSTOMER TOTALS (DOUBLE ARRAY)
    double[] sums = sumMap.get(customer.getId());
    // Agar data nahi mila toh default 0.0 set karein
    if (sums == null) {
        sums = new double[]{0.0, 0.0, 0.0};
    }
    // Model update (Check karein ki setWorkSums double[] accept karta ho)
    customer.setWorkSums(sums);

    // Database update directly with doubles (No more ""+ or Strings)
    updateCustomerFinancials(customer.getId(), sums[0], sums[1], sums[2]);
   }

    
    
     
   public Map<Long, double[]> getCustomerWorkSums() {
    Map<Long, double[]> map = new HashMap<>();
    SQLiteDatabase db = getReadableDatabase();
    String sql =
            "SELECT c.id, " +
            "IFNULL(SUM(w.bill),0), " +
            "IFNULL(SUM(w.paid),0) " +
            "FROM customer c " +
            "LEFT JOIN category cat ON cat.customer_id = c.id " +
            "LEFT JOIN work w ON w.category_id = cat.id " +
            "GROUP BY c.id";
    Cursor c = db.rawQuery(sql, null);
    while (c.moveToNext()) {
        long customerId = c.getLong(0);
        double bill = c.getDouble(1);
        double paid = c.getDouble(2);
        double due  = bill-paid;
        map.put(customerId, new double[]{bill, paid, due});
    }
    c.close();
    return map;
  }
    
    
   

   
    
    
   public Map<Long, String[]> getCategoryWorkSums() {

    Map<Long, String[]> map = new HashMap<>();
    SQLiteDatabase db = getReadableDatabase();

    // 🔥 First get all categories
    Cursor cCat = db.rawQuery(
            "SELECT id, title FROM category",
            null
    );

    while (cCat.moveToNext()) {

        long categoryId = cCat.getLong(0);
        String title = cCat.getString(1);

        String quantity = "";
        String bill = "Bill 0";
        String paid = "Paid 0";
        String due  = "Due 0";

        // ================= NORMAL HISAB =================
        if (!"Spend_Profit Hisab".equals(title)) {

            Cursor c = db.rawQuery(
                    "SELECT " +
                            "IFNULL(SUM(quantity),0), " +
                            "IFNULL(SUM(bill),0), " +
                            "IFNULL(SUM(paid),0), " +
                            "IFNULL(SUM(due),0) " +
                            "FROM work WHERE category_id=?",
                    new String[]{String.valueOf(categoryId)}
            );

            if (c.moveToFirst()) {

                double kk = c.getDouble(0);
                double billV = c.getDouble(1);
                double paidV = c.getDouble(2);
                double dueV  = c.getDouble(3);

                bill = "Bill " + billV;
                paid = "Paid " + paidV;
                due  = "Due "  + dueV;

                switch (title) {

                    case "Land Hisab":
                        int bigha = (int) (kk / 20);
                        int bb = bigha * 20;
                        int kata = (int) kk - bb;
                        quantity = bigha + "." + kata + "K";
                        break;

                    case "Trip Hisab":
                        quantity = kk + " Trip";
                        break;

                    case "Monthely Hisab":
                        quantity = "(" + daysToYMD((long) kk) + ")";
                        break;

                    case "Payment Hisab":
                        quantity = "";
                        bill = "";
                        due = "";
                        break;

                    default:
                        quantity = "";
                        break;
                }
            }
            c.close();
        }

        // ================= SPEND PROFIT HISAB =================
        else {

            Cursor c = db.rawQuery(
                    "SELECT " +
                            "IFNULL(SUM(spend),0), " +
                            "IFNULL(SUM(profit),0), " +
                            "IFNULL(SUM(cashout),0), " +
                            "IFNULL(SUM(credit),0) " +
                            "FROM work_spend_profit WHERE category_id=?",
                    new String[]{String.valueOf(categoryId)}
            );

            if (c.moveToFirst()) {

                double spend   = c.getDouble(0);
                double profit  = c.getDouble(1);
                double cashout = c.getDouble(2);
                double credit  = c.getDouble(3);

                quantity = "Spend " + spend;
                bill = "Profit " + profit;
                paid = "Cashout " + cashout;
                due  = "Credit " + credit;
            }
            c.close();
        }

        map.put(categoryId, new String[]{quantity, bill, paid, due});
    }

    cCat.close();
    return map;
   }

    
    
   
    
   
   public Map<String, String[]> getDateWiseWorkSums() {

    Map<String, String[]> map = new HashMap<>();
    SQLiteDatabase db = getReadableDatabase();

    // 🔹 Step-1: normal work table (all except Spend_Profit)
    String sql =
            "SELECT w.category_id, c.title, w.date, " +
            "IFNULL(SUM(w.quantity),0), " +
            "IFNULL(SUM(w.bill),0), " +
            "IFNULL(SUM(w.paid),0), " +
            "IFNULL(SUM(w.due),0) " +
            "FROM work w " +
            "LEFT JOIN category c ON c.id = w.category_id " +
            "GROUP BY w.category_id, w.date";

    Cursor c = db.rawQuery(sql, null);

    while (c.moveToNext()) {

        long catId   = c.getLong(0);
        String title = c.getString(1);
        String date  = c.getString(2);

        // ❌ skip Spend_Profit here
        if ("Spend_Profit Hisab".equals(title)) continue;

        double qty  = c.getDouble(3);
        double billV = c.getDouble(4);
        double paidV = c.getDouble(5);
        double dueV  = c.getDouble(6);

        String bill = "Bill " + billV;
        String paid = "Paid " + paidV;
        String due  = "Due "  + dueV;

        String quantity;

        switch (title) {

            case "Land Hisab":
                int bigha = (int) (qty / 20);
                int bb = bigha * 20;
                int kata = (int) qty - bb;
                quantity = bigha + "." + kata + "K";
                break;

            case "Trip Hisab":
                quantity = qty + " Trip";
                break;

            case "Contract Hisab":
                quantity = qty + " Land";
                break;

            case "Monthely Hisab":
                quantity = "(" + daysToYMD((long) qty) + ")";
                break;

            case "Payment Hisab":
                quantity = "";
                bill = "";
                due = "";
                break;

            default:
                quantity = "";
                break;
        }

        String key = catId + "|" + date;
        map.put(key, new String[]{quantity, bill, paid, due});
    }
    c.close();

    // 🔹 Step-2: Spend_Profit Hisab (separate table)
    Cursor c2 = db.rawQuery(
            "SELECT sp.category_id, c.title, sp.date, " +
            "IFNULL(SUM(sp.spend),0), " +
            "IFNULL(SUM(sp.profit),0), " +
            "IFNULL(SUM(sp.cashout),0), " +
            "IFNULL(SUM(sp.credit),0) " +
            "FROM work_spend_profit sp " +
            "LEFT JOIN category c ON c.id = sp.category_id " +
            "GROUP BY sp.category_id, sp.date",
            null
    );

    while (c2.moveToNext()) {

        long catId   = c2.getLong(0);
        String title = c2.getString(1);
        String date  = c2.getString(2);

        if (!"Spend_Profit Hisab".equals(title)) continue;

        double spend   = c2.getDouble(3);
        double profit  = c2.getDouble(4);
        double cashout = c2.getDouble(5);
        double credit  = c2.getDouble(6);

        String quantity = "Spend " + spend;
        String bill = "Profit " + profit;
        String paid = "Cashout " + cashout;
        String due  = "Credit " + credit;

        String key = catId + "|" + date;
        map.put(key, new String[]{quantity, bill, paid, due});
    }

    c2.close();
    return map;
   }

    
    
    
  public static String daysToYMD(long totalDays) {

    if (totalDays <= 0) return "0Y 0M 0D";

    long years = totalDays / 365;
    long remainingDaysAfterYear = totalDays % 365;

    long months = remainingDaysAfterYear / 30;
    long days = remainingDaysAfterYear % 30;

    return years + "Y " + months + "M " + days + "D";
   }

    
    
    
}




