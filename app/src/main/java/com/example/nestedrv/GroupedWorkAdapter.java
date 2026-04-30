package com.example.nestedrv;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.icu.util.Calendar;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class GroupedWorkAdapter extends RecyclerView.Adapter<GroupedWorkAdapter.GroupVH> {

    private List<GroupedWorkModel> list;
    CategoryModel category;
    
    CategoryAdapter categoryAdapter;
    CustomerModel customerModel;
    WorkAdapter workAdapter;
    

    int categoryPos;
    public GroupedWorkAdapter(
        List<GroupedWorkModel> list,
        int categoryPos,
        CategoryModel category,
        CustomerModel customerModel,
        CategoryAdapter categoryAdapter
    ) {
    this.list = list;
    this.categoryPos = categoryPos;
    this.category = category;
    this.customerModel = customerModel;
    this.categoryAdapter = categoryAdapter;
    }

    
    
    @NonNull
    @Override
    public GroupVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_groupedwork, parent, false);
        return new GroupVH(v);
    }

    
   @Override
   public void onBindViewHolder(@NonNull GroupVH holder, int position) {
    
    GroupedWorkModel groupedWorkModel = list.get(position);
    holder.groupedDate.setText(groupedWorkModel.getDate());

    String[] sums = groupedWorkModel.getGroupedWorkSums();
    if (sums != null ) {
        holder.groupedTotal.setText(sums[0]+" " + sums[1]+" " + sums[2]+" " + sums[3]);
    }
    // Toast.makeText(holder.itemView.getContext(), "test", Toast.LENGTH_SHORT).show();
        
    // ✅ Header sirf first group me
    holder.rvWorkList.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext()));
    holder.rvWorkList.setNestedScrollingEnabled(false);
       
    holder.rvWorkList.addOnItemTouchListener(new RecyclerView.OnItemTouchListener() {
    @Override
    public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
        int action = e.getAction();
        
        // Jab user screen ko touch kare (ACTION_DOWN)
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            ViewParent parent = rv.getParent();
            
            while (parent != null) {
                // Yahan R.id.main_parent_rv us Parent ki ID hai jise aap scroll hone se rokna chahte hain
                if (parent instanceof RecyclerView && ((View) parent).getId() == R.id.customerRecycler) {
                    // Ye line specific parent ko scroll hone se rok degi
                    parent.requestDisallowInterceptTouchEvent(true);
                    break; // Specific parent mil gaya, ab loop band kar dein
                }
                parent = parent.getParent();
            }
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            // Jab user finger hata de, tab sab normal kar dein
            rv.getParent().requestDisallowInterceptTouchEvent(false);
        }
        return false;
    }

    @Override
    public void onTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {}

    @Override
    public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {}
});


        
        
        
       
        
       // 🔥 WorkAdapter with Edit / Delete support
        workAdapter = new WorkAdapter( groupedWorkModel.getWorks(), categoryPos, category.getTitle(), new WorkAdapter.OnWorkActionListener() {
        @Override
        public void onEdit(WorkModel work, int catPos) {
        categoryAdapter.showUpdateWorkDialog(holder.itemView.getContext(),category,work,customerModel, catPos, workAdapter);
        }

        @Override
        public void onDelete(WorkModel work, int catPos) {
        categoryAdapter.showDeleteWorkDialog(holder.itemView.getContext(),category,work,catPos,customerModel);
        }
                
        });

        holder.rvWorkList.setAdapter(workAdapter);

  }

   
   

    
   private void showDatePicker(Context context, EditText etDate) {
    Calendar cal = Calendar.getInstance();

    DatePickerDialog dialog = new DatePickerDialog(
            context,
            (view, year, month, day) -> {
                String date = String.format(
                        Locale.getDefault(),
                        "%04d-%02d-%02d",
                        year, month + 1, day
                );
                etDate.setText(date);
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
    );
    dialog.show();
   }
    
    
    @Override
    public int getItemCount() {
        return list.size();
    }
    
    
   static class GroupVH extends RecyclerView.ViewHolder {
    TextView groupedDate;
    TextView groupedTotal;
    RecyclerView rvWorkList;
    
    GroupVH(View v) {
        super(v);
        groupedDate = v.findViewById(R.id.groupedDate);
        groupedTotal = v.findViewById(R.id.groupedTotal);
        rvWorkList = v.findViewById(R.id.rvWorkList);
    }
   }
}


