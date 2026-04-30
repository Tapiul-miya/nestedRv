package com.example.nestedrv;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class WorkAdapter extends RecyclerView.Adapter<WorkAdapter.VH> {

    List<WorkModel> list;
    String categoryTitle;
    OnWorkActionListener listener;
    
    private static final Map<String, List<Integer>> CATEGORY_COL_MAP = new LinkedHashMap<>();
  static {
    CATEGORY_COL_MAP.put("Land Hisab",
            Arrays.asList(1,3,4,5,6,7,8,9,10,11));

    CATEGORY_COL_MAP.put("Trip Hisab",
            Arrays.asList(1,2,3,4,6,7,8,9,10,11));

    CATEGORY_COL_MAP.put("Hour Hisab",
            Arrays.asList(1,2,3,4,6,8,10,11));

    CATEGORY_COL_MAP.put("Contract Hisab",
            Arrays.asList(1,3,4,8,10,11));

    CATEGORY_COL_MAP.put("Monthely Hisab",
            Arrays.asList(1,2,3,4,5,6,7,8,9,10,11));
        
    CATEGORY_COL_MAP.put("Billing Hisab",
            Arrays.asList(7,8,9,10,11));
        
    CATEGORY_COL_MAP.put("Payment Hisab",
            Arrays.asList(9,10));
        
    CATEGORY_COL_MAP.put("Spend_Profit Hisab",
            Arrays.asList(3,4,5,6,7,8,9,10));
        
    CATEGORY_COL_MAP.put("Bill_Payment Hisab",
            Arrays.asList(1,7,4,5,6,8,9,10,11));
  }


   // col index 1..11 ke liye width (dp)
private static final Map<String, Map<Integer, Integer>> CATEGORY_COL_WIDTH_MAP = new LinkedHashMap<>();

static {
    // 🔹 Land Hisab
    Map<Integer, Integer> land = new LinkedHashMap<>();
    land.put(1, 80);
    land.put(3, 130);
    land.put(4, 80);
    land.put(5, 80);
    land.put(6, 80);
    land.put(7, 130);
    land.put(8, 80);
    land.put(9, 130);
    land.put(10, 80);
    land.put(11, 80);
    CATEGORY_COL_WIDTH_MAP.put("Land Hisab", land);

    // 🔹 Trip Hisab
    Map<Integer, Integer> trip = new LinkedHashMap<>();
    trip.put(1, 80);
    trip.put(2, 130);
    trip.put(3, 135);
    trip.put(4, 75);
    trip.put(6, 75);
    trip.put(7, 130);
    trip.put(8, 80);
    trip.put(9, 130);
    trip.put(10, 80);
    trip.put(11, 80);
    CATEGORY_COL_WIDTH_MAP.put("Trip Hisab", trip);

    // 🔹 Hour Hisab
    Map<Integer, Integer> hour = new LinkedHashMap<>();
    hour.put(1, 80);
    hour.put(2, 80);
    hour.put(3, 100);
    hour.put(4, 100);
    hour.put(6, 120);
    hour.put(8, 120);
    hour.put(10, 140);
    hour.put(11, 140);
    CATEGORY_COL_WIDTH_MAP.put("Hour Hisab", hour);

    // 🔹 Contract Hisab
    Map<Integer, Integer> contract = new LinkedHashMap<>();
    contract.put(1, 90);
    contract.put(3, 120);
    contract.put(4, 120);
    contract.put(8, 150);
    contract.put(10, 150);
    contract.put(11, 150);
    CATEGORY_COL_WIDTH_MAP.put("Contract Hisab", contract);

    // 🔹 Monthely Hisab
    Map<Integer, Integer> billing = new LinkedHashMap<>();
    billing.put(7, 130);
    billing.put(8, 80);
    billing.put(9, 130);
    billing.put(10, 80);
    billing.put(11, 80);
    CATEGORY_COL_WIDTH_MAP.put("Billing Hisab", billing);
        
        
    // 🔹 Monthely Hisab
    Map<Integer, Integer> monthly = new LinkedHashMap<>();
    monthly.put(1, 130);
    monthly.put(2, 90);
    monthly.put(3, 90);
    monthly.put(4, 80);
    monthly.put(5, 90);
    monthly.put(6, 80);
    monthly.put(7, 130);
    monthly.put(8, 80);
    monthly.put(9, 130);
    monthly.put(10, 80);
    monthly.put(11, 80);
    CATEGORY_COL_WIDTH_MAP.put("Monthely Hisab", monthly);
        
    // 🔹 Payment Hisab
    Map<Integer, Integer> payment = new LinkedHashMap<>();
    payment.put(9, 150);
    payment.put(10, 80);
    CATEGORY_COL_WIDTH_MAP.put("Payment Hisab", payment);
        
    // 🔹 Spend_Profit Hisab
    Map<Integer, Integer> spend_profit = new LinkedHashMap<>();
    spend_profit.put(3, 130);
    spend_profit.put(4, 80);
    spend_profit.put(5, 130);
    spend_profit.put(6, 80);
    spend_profit.put(7, 80);
    spend_profit.put(8, 130);
    spend_profit.put(9, 80);
    spend_profit.put(10, 80);
    CATEGORY_COL_WIDTH_MAP.put("Spend_Profit Hisab", spend_profit);
        
       // 🔹 Bill_Payment Hisab
    Map<Integer, Integer> bill_payment = new LinkedHashMap<>();
    bill_payment.put(1, 100);
    bill_payment.put(7, 160);
    bill_payment.put(4, 80);
    bill_payment.put(5, 160);
    bill_payment.put(6, 80);
    
    bill_payment.put(8, 80);
    bill_payment.put(9, 160);
    bill_payment.put(10, 80);
    bill_payment.put(11, 80);
    CATEGORY_COL_WIDTH_MAP.put("Bill_Payment Hisab", bill_payment);
}

    
   
    
    int categoryPos;
    public WorkAdapter(List<WorkModel> list, int categoryPos, String categoryTitle, OnWorkActionListener listener) {
        this.list = list;
        this.categoryPos = categoryPos;
        this.categoryTitle = categoryTitle;
        this.listener = listener;
    }

    public interface OnWorkActionListener {
        void onEdit(WorkModel work, int position);
        void onDelete(WorkModel work, int position);
    }

    
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()) .inflate(R.layout.item_work, parent, false);
        return new VH(v);
    }
     
   @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {

       //Toast.makeText(h.itemView.getContext(), "test", Toast.LENGTH_SHORT).show();
        
    WorkModel w = list.get(pos);
    h.rowContainer.removeAllViews();

    List<Integer> cols = CATEGORY_COL_MAP.get(categoryTitle);
    if (cols == null) return;

    for (int c : cols) {

        TextView tv = new TextView(h.itemView.getContext());

        tv.setTextSize(14);
        tv.setPadding(10, 8, 10, 8);
        //tv.setBackgroundResource(android.R.drawable.editbox_background);
        tv.setBackgroundResource(R.drawable.excel_cell_bg);

            
        Map<Integer, Integer> widthMap = CATEGORY_COL_WIDTH_MAP.get(categoryTitle);

        int widthDp = 100;
        if (widthMap != null && widthMap.containsKey(c)) {
        widthDp = widthMap.get(c);
        }

        int widthPx = (int) TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        widthDp,
        h.itemView.getResources().getDisplayMetrics()
        );

        LinearLayout.LayoutParams params =
        new LinearLayout.LayoutParams(
        widthPx,
        ViewGroup.LayoutParams.WRAP_CONTENT
        );
        tv.setLayoutParams(params);

        tv.setText(getColValue(w, c));
        h.rowContainer.addView(tv);
    }

    // 🔥 click
    h.itemView.setOnClickListener(v -> {
    int adapterPos = h.getAdapterPosition();
    if (adapterPos == RecyclerView.NO_POSITION) return;

    //Toast.makeText(v.getContext(), "test"+categoryPos, Toast.LENGTH_SHORT).show();
        
    new AlertDialog.Builder(v.getContext())
            .setTitle("Choose Action")
            .setItems(new String[]{"Edit", "Delete"}, (d, which) -> {
                if (which == 0 && listener != null)
                    listener.onEdit(list.get(adapterPos), categoryPos);
                       
                else if (which == 1 && listener != null)
                    listener.onDelete(list.get(adapterPos), categoryPos);
            })
            .show();
    });
        
        
       
        
        
  }

    
   private String getColValue(WorkModel w, int col) {
    switch (col) {
        case 1: return w.getCol1();
        case 2: return w.getCol2();
        case 3: return w.getCol3();
        case 4: return w.getCol4();
        case 5: return w.getCol5();
        case 6: return w.getCol6();
        case 7: return w.getCol7();
        case 8: return w.getCol8();
        case 9: return w.getCol9();
        case 10:return w.getCol10();
        case 11:return w.getCol11();
    }
    return "0";
  }

   
    
    
    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        LinearLayout rowContainer;
        
        VH(View v) {
            super(v);
            rowContainer = v.findViewById(R.id.rowContainer);
        }
    }
}

