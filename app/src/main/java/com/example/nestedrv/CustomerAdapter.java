package com.example.nestedrv;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;


public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerVH> {

    private List<CustomerModel> list;
    CategoryAdapter categoryAdapter;
    OnWorkChangedListenerr listener;

    public CustomerAdapter(
        List<CustomerModel> list,
        OnWorkChangedListenerr listener
     ) {
    this.list = list;
    this.listener = listener;
    }

    
   
    @NonNull
    @Override
    public CustomerVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_customer, parent, false);
        return new CustomerVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerVH holder, int positionn) {
        CustomerModel customerModel = list.get(positionn);
        holder.customerName.setText(
        "Name: " + customerModel.getName() +
        "\nMobile: " + customerModel.getMobile() +
        "\nAddress: " + customerModel.getAddress()
         );
       holder.customerName.setOnClickListener(v -> {
       showEditDeleteCustomerDialog(
            v.getContext(),
            customerModel,
            holder.getAdapterPosition()
       );
       });



        double[] sums = customerModel.getWorkSums();
        if (sums != null ) {
        holder.customerTotal.setText("Bill"+sums[0]+" | Paid"+sums[1]+" | Due"+sums[2]);
        }
        
       // Toast.makeText(holder.itemView.getContext(), "test", Toast.LENGTH_SHORT).show();
        
        holder.rvCategory.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
        
        holder.rvCategory.setNestedScrollingEnabled(false);
         
        categoryAdapter =
        new CategoryAdapter(
        customerModel.getCategories(),
        positionn,
        customerModel,
        (cPos, catPos) -> {
        listener.onWorkChanged(cPos,catPos);
        double[] sumss = customerModel.getWorkSums();
        if (sumss != null ) {
        holder.customerTotal.setText("Bill"+sumss[0]+" | Paid"+sumss[1]+" | Due"+sumss[2]);
        }
        }
        );
        
        holder.rvCategory.setAdapter(categoryAdapter);

        
       holder.btnAddCategory.setOnClickListener(v -> {
       showAddCategoryDialog(
            v.getContext(),
            customerModel,
            categoryAdapter,
            holder.rvCategory
       );
       });

        
        

    }

    
   
    
   private void showEditDeleteCustomerDialog(
        Context context,
        CustomerModel customer,
        int position) {

    // विकल्प में "Call" जोड़ा गया
    String[] options = {"Call", "Edit", "Delete"};

    new AlertDialog.Builder(context)
            .setTitle("Customer Options")
            .setItems(options, (dialog, which) -> {

                if (which == 0) {
                    // CALL - मोबाइल नंबर डायल पैड पर भेजें
                    String number = customer.getMobile();
                    if (number != null && !number.isEmpty()) {
                        Intent intent = new Intent(Intent.ACTION_DIAL);
                        intent.setData(Uri.parse("tel:" + number));
                        context.startActivity(intent);
                    } else {
                        Toast.makeText(context, "Mobile number not available", Toast.LENGTH_SHORT).show();
                    }
                } else if (which == 1) {
                    // EDIT
                    showEditCustomerDialog(context, customer, position);
                } else {
                    // DELETE
                    confirmDeleteCustomer(context, customer, position);
                }
            })
            .show();
   }


   private void showEditCustomerDialog(
        Context context,
        CustomerModel customer,
        int position) {

    DBHelper db = new DBHelper(context);

    LinearLayout root = new LinearLayout(context);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(40, 30, 40, 10);

    // ---- AutoCompleteTextView for Unique Names ----
    AutoCompleteTextView etName = new AutoCompleteTextView(context);
    etName.setHint("Name");
    etName.setText(customer.getName());
    etName.setThreshold(1); // 1 अक्षर टाइप करते ही लिस्ट दिखेगी

    // DB से यूनिक नाम लाकर अडैप्टर सेट करें
    List<String> uniqueNames = db.getAllCustomerNames(); // (इसमें SQL DISTINCT लगा होना चाहिए)
    ArrayAdapter<String> nameAdapter = new ArrayAdapter<>(context, 
            android.R.layout.simple_dropdown_item_1line, uniqueNames);
    etName.setAdapter(nameAdapter);

    EditText etMobile = new EditText(context);
    etMobile.setHint("Mobile");
    etMobile.setInputType(InputType.TYPE_CLASS_PHONE);
    etMobile.setText(customer.getMobile());

    // ---- Address (With Suggestions) ----
    AutoCompleteTextView etAddress = new AutoCompleteTextView(context);
    etAddress.setHint("Address");
    etAddress.setText(customer.getAddress());
    etAddress.setThreshold(1); // 1 अक्षर टाइप करते ही पुराने एड्रेस दिखेंगे
    
    // DB से यूनिक एड्रेस लाने के लिए (इसे DBHelper में जोड़ना होगा)
    List<String> uniqueAddresses = db.getAllCustomerAddresses();
    etAddress.setAdapter(new ArrayAdapter<>(context, android.R.layout.simple_dropdown_item_1line, uniqueAddresses));


    root.addView(etName);
    root.addView(etMobile);
    root.addView(etAddress);

    new AlertDialog.Builder(context)
            .setTitle("Edit Customer")
            .setView(root)
            .setPositiveButton("Update", (dialog, which) -> {

                String newName = etName.getText().toString().trim();
                
                if (newName.isEmpty()) {
                    Toast.makeText(context, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                customer.setName(newName);
                customer.setMobile(etMobile.getText().toString().trim());
                customer.setAddress(etAddress.getText().toString().trim());

                db.updateCustomer(customer);
                notifyItemChanged(position);
            })
            .setNegativeButton("Cancel", null)
            .show();
   }


   private void confirmDeleteCustomer(
        Context context,
        CustomerModel customer,
        int position) {

    DBHelper db = new DBHelper(context);

    new AlertDialog.Builder(context)
            .setTitle("Delete Customer")
            .setMessage("Are you sure you want to delete this customer?")
            .setPositiveButton("Delete", (dialog, which) -> {

                db.deleteCustomer(customer.getId());
                list.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, list.size());
            })
            .setNegativeButton("Cancel", null)
            .show();
  }

    
    
    
   
    
    @Override
    public int getItemCount() {
        return list.size();
    }

    static class CustomerVH extends RecyclerView.ViewHolder {
        TextView customerName;
        TextView customerTotal;
        RecyclerView rvCategory;
        ImageView btnAddCategory;
        
        CustomerVH(View itemView) {
            super(itemView);
            customerTotal = itemView.findViewById(R.id.customerTotal);
            btnAddCategory = itemView.findViewById(R.id.btnAddCategory );
            customerName = itemView.findViewById(R.id.customerName);
            rvCategory = itemView.findViewById(R.id.rvCategory);
        }
    }
    
    
    
    
    
    
   List<String> categoryList = Arrays.asList(
        "Land Hisab",
        "Trip Hisab",
        "Contract Hisab",
        "Hour Hisab",
        "Monthely Hisab",
        "Billing Hisab",
        "Payment Hisab",
        "Spend_Profit Hisab",
        "Bill_Payment Hisab"
        );

    private void showAddCategoryDialog(
        Context context,
        CustomerModel customer,
        CategoryAdapter categoryAdapter,
        RecyclerView rvCategory
   ) {


    DBHelper db = new DBHelper(context);

    // Root layout
    LinearLayout root = new LinearLayout(context);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(40, 30, 40, 10);

    // ---------- Category Title (Spinner) ----------
    TextView tvTitle = new TextView(context);
    tvTitle.setText("Category Title");
    tvTitle.setTextSize(16);

    Spinner spinner = new Spinner(context);

    ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
            context,
            android.R.layout.simple_spinner_dropdown_item,
            categoryList   // spinner = title list
    );
    spinner.setAdapter(spinnerAdapter);

    // ---------- Category Type (EditText) ----------
    TextView tvType = new TextView(context);
    tvType.setText("Category Type");
    tvType.setTextSize(16);

    EditText etType = new EditText(context);
    etType.setHint("Enter category type");
    etType.setInputType(InputType.TYPE_CLASS_TEXT);
    etType.setPadding(20, 20, 20, 20);

    // ---------- Add Views ----------
    root.addView(tvTitle);
    root.addView(spinner);

    root.addView(tvType);
    root.addView(etType);

    // ---------- Dialog ----------
    new AlertDialog.Builder(context)
            .setTitle("Add Category")
            .setView(root)
            .setPositiveButton("Add", (dialog, which) -> {

                String categoryTitle = spinner.getSelectedItem().toString();
                String categoryType = etType.getText().toString().trim();

                if (categoryType.isEmpty()) {
                    Toast.makeText(context,
                            "Please enter category type",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                long catId = db.insertCategory(
                        customer.getId(),
                        categoryTitle,
                        categoryType
                        );

                CategoryModel newCategory = new CategoryModel(
                        catId,
                        categoryTitle,
                        categoryType,
                        new ArrayList<>()
                        );

//                Toast.makeText(context, "test"+(customer.getCategories().size()-1), Toast.LENGTH_SHORT).show();
  
               customer.getCategories().add(newCategory);
               int newPos = customer.getCategories().size() - 1;
               categoryAdapter.notifyItemInserted(newPos);
               // 🔥 RecyclerView layout complete hone ke baad scroll
               rvCategory.post(() -> {
               rvCategory.smoothScrollToPosition(newPos);
               });
                
                
            })
            .setNegativeButton("Cancel", null)
            .show();
   }



    
    
    
    
    
    
    
   
    
}

