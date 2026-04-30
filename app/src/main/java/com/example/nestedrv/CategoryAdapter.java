package com.example.nestedrv;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.icu.text.SimpleDateFormat;
import android.icu.util.Calendar;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


import com.udojava.evalex.Expression;
import javax.script.ScriptEngineManager;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.util.regex.Pattern;
import java.util.regex.Matcher;



public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryVH> {

    private List<CategoryModel> list;
    int categoryPos;
    private CustomerModel customerModel;   // ✅ ADD
    private OnWorkChangedListener workChangedListener;
    OnWorkChangedListenerr workChangedListenerr;
    
    GroupedWorkAdapter groupedWorkAdapter;
  
    List<String> landHeader = Arrays.asList(
        "Details","LandStatement", "Kata", "Bigha", "PerBigha", "BillDetails", "Bill", "PaidDetails", "Paid", "Due");
    private final int[] landwidthsDp = {80, 130, 80, 80, 80, 130, 80, 130, 80, 80}; 
    
    List<String> tripHeader = Arrays.asList(
        "Details", "Bed", "TripStatement", "Trip", "PerTrip", "BillDetails", "Bill", "PaidDetails", "Paid", "Due");
    private final int[] tripwidthsDp = {80, 130, 135, 75, 75, 130, 80, 130, 80, 80}; 
    
    List<String> contractHeader = Arrays.asList(
        "Details", "ContractStatement", "Amount", "BillDetails", "Bill", "PaidDetails", "Paid", "Due");
    private final int[] contractwidthsDp = {80, 130, 80, 130, 80, 130, 80, 80}; 
    
    List<String> monthelyHeader = Arrays.asList(
        "Details", "StartDate", "EndDate", "TotalDay", "TotalYMD", "PerMonth", "BillDetails", "Bill", "PaidDetails", "Paid", "Due");
    private final int[] monthewidthsDp = {130, 90, 90, 80, 90, 80, 130, 80, 130, 80, 80}; 
    
    List<String> hourHeader = Arrays.asList(
        "Details", "StartTime", "StopTime", "TotalMin", "TotalTime", "PerHour", "BillDetails", "Bill", "PaidDetails", "Paid", "Due");
    private final int[] hourwidthsDp = {130, 80, 80, 80, 80, 80, 130, 80, 130, 80, 80};
    
    
    List<String> billingHeader = Arrays.asList(
        "BillDetails", "Bill", "PaidDetails", "Paid", "Due");
    private final int[] billingwidthsDp = {130, 80, 130, 80, 80};
    
    
    List<String> paymentHeader = Arrays.asList(
        "PaidDetails", "Paid");
    private final int[] paymentwidthsDp = {150, 80};
    
    
    List<String> spend_profitHeader = Arrays.asList(
        "AmountDetails", "Amount", "SpendDetails", "Spend", "Profit", "CashoutDetails", "Cashout", "Credit");
    private final int[] spend_profitwidthsDp = {130, 80, 130, 80, 80, 130, 80, 80};
    
    
    List<String> sparePartsHeader = Arrays.asList(
        "PartName", "Part_Number", "Category", "Manufacturer", "StockQty", "MinStock", "UnitPrice");
    private final int[] sparePartswidthsDp = {80, 150, 100, 80, 80, 90, 80};

    
    List<String> masjidFinanceHeader = Arrays.asList(
        "Date", "Description", "Category", "Income/Daan", "Expense/Kharch", "PaymentMode", "Balance");
    private final int[] masjidFinanceWidthsDp = {100, 160, 110, 100, 110, 100, 100};

    
   List<String> BillPaymentHeader = Arrays.asList(
        "Name", "BillDetails", "CurrentBill", "SpendDetails", "Spend", "Bill", "PaidDetails","Paid","Due");
    private final int[] BillPaymentWidthsDp = {100, 160, 80, 160, 80, 80, 160,80,80};

      
   private List<String> getHeadersByCategory(String title) {
    switch (title) {
        case "Land Hisab":
        return landHeader;

        case "Trip Hisab":
        return tripHeader;
           
        case "Contract Hisab":
        return contractHeader;

        case "Monthely Hisab":
        return monthelyHeader;
           
        case "Hour Hisab":
        return hourHeader;
            
        case "Billing Hisab":
        return billingHeader;
            
        case "Payment Hisab":
        return paymentHeader;
            
        case "Spend_Profit Hisab":
        return spend_profitHeader;
            
        case "Bill_Payment Hisab":
        return BillPaymentHeader;
    }
    return new ArrayList<>();
   }
    
    
    
    
    
    public CategoryAdapter(
    List<CategoryModel> list,
    int categoryPos,
    CustomerModel customerModel,
    OnWorkChangedListenerr listener
    ) {
    this.list = list;
    this.categoryPos = categoryPos;
    this.customerModel = customerModel;
    this.workChangedListenerr = listener;
    }

    
    public interface OnWorkChangedListener {
    void onWorkAdded();
    }
    
    
    

    @NonNull
    @Override
    public CategoryVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    return new CategoryVH( LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false) );
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryVH holder, int position) {
       int categoryPos = holder.getAdapterPosition();
        
       CategoryModel categoryModel = list.get(position);
       holder.categoryName.setText("Category: "+categoryModel.getTitle()+"\nType: "+categoryModel.getType());

       holder.categoryName.setOnClickListener(v -> {
       showEditDeleteCategoryDialog(
       v.getContext(),
       categoryModel,
       holder.getAdapterPosition()
       );
       });

         
       String[] sums = categoryModel.getWorkSums();
       if (sums != null) {
       holder.categoryTotal.setText( sums[0]+" | "+sums[1]+" | "+sums[2] + " | "+sums[3]  );
       }

        
         
        
       // ================= HEADER SETUP =================
    holder.headerContainer.removeAllViews();

    List<String> headers;
    int[] widthsDp;

    switch (categoryModel.getTitle()) {
    case "Land Hisab":
        headers = landHeader;
        widthsDp = landwidthsDp;
        break;

    case "Trip Hisab":
        headers = tripHeader;
        widthsDp = tripwidthsDp;
        break;

    case "Hour Hisab":
        headers = hourHeader;
        widthsDp = hourwidthsDp;
        break;

    case "Contract Hisab":
        headers = contractHeader;
        widthsDp = contractwidthsDp;
        break;

    case "Monthely Hisab":
        headers = monthelyHeader;
        widthsDp = monthewidthsDp;
        break;
            
    case "Billing Hisab":
        headers = billingHeader;
        widthsDp = billingwidthsDp;
        break;

    case "Payment Hisab":
        headers = paymentHeader;
        widthsDp = paymentwidthsDp;
        break;
            
    case "Spend_Profit Hisab":
        headers = spend_profitHeader;
        widthsDp = spend_profitwidthsDp;
        break;   
            
    case "Bill_Payment Hisab":
        headers = BillPaymentHeader;
        widthsDp = BillPaymentWidthsDp;
        break;   
            
    default:
        headers = new ArrayList<>();
        widthsDp = new int[]{};
     }

        
    for (int i = 0; i < headers.size(); i++) {
    TextView tv = new TextView(holder.itemView.getContext());
    tv.setBackgroundResource(R.drawable.excel_header_bg);
    int widthPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, widthsDp[i],
    holder.itemView.getResources().getDisplayMetrics()
    );
    LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
    tv.setLayoutParams(params);
    tv.setText(headers.get(i));
    tv.setPadding(10, 8, 10, 8);
    tv.setTextSize(14);
    tv.setTypeface(null, Typeface.BOLD);
    holder.headerContainer.addView(tv);
    }

        

        holder.rvGroupedWork.setLayoutManager(
                new LinearLayoutManager(holder.itemView.getContext())
        );
        holder.rvGroupedWork.setNestedScrollingEnabled(false);
        
        groupedWorkAdapter =
        new GroupedWorkAdapter(
                categoryModel.getGroupedWorks(),
                position,
                categoryModel,
                customerModel,   // 🔥 PASS
                this
        );


        holder.rvGroupedWork.setAdapter(groupedWorkAdapter);
        
        holder.btnAddWork.setOnClickListener(v -> {
        showAddWorkDialog(v.getContext(),categoryModel,groupedWorkAdapter);
        });


    }

    
   
   private void showEditDeleteCategoryDialog(
        Context context,
        CategoryModel category,
        int position
    ) {
    String[] options = {"SaveToPDF", "Edit", "Delete"};

    new AlertDialog.Builder(context)
            .setTitle("Category Options")
            .setItems(options, (dialog, which) -> {

                if (which == 0) { // ✅ SaveToPDF
                    saveCategoryToPdf(context, category);
                } else if (which == 1) {
                    showEditCategoryDialog(context, category, position);
                } else if (which == 2) {
                    confirmDeleteCategory(context, category, position);
                }

            })
            .show();
    }

    
    
    
    

   private void saveCategoryToPdf(Context context, CategoryModel category) {

    PdfDocument pdf = new PdfDocument();

    // ================= PAINTS =================
    Paint titlePaint = new Paint();
    Paint headerPaint = new Paint();
    Paint textPaint = new Paint();
    Paint datePaint = new Paint();
    Paint linePaint = new Paint();

    titlePaint.setTextSize(18);
    titlePaint.setFakeBoldText(true);

    headerPaint.setTextSize(11);
    headerPaint.setFakeBoldText(true);

    textPaint.setTextSize(10);

    datePaint.setTextSize(12);
    datePaint.setFakeBoldText(true);

    linePaint.setStrokeWidth(1);

    // ================= PAGE CONFIG =================
    int pageWidth = 595;   // A4
    int pageHeight = 842;
    int xStart = 20;
    int yStart = 40;
    int y = yStart;
    int pageNo = 1;

    List<String> headers = getHeadersByCategory(category.getTitle());
    int[] widthsPx = getWidthsByCategory(category.getTitle(), context);
    widthsPx = fitWidthsToPage(widthsPx, pageWidth, xStart);

    PdfDocument.Page page =
            pdf.startPage(new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNo).create());
    Canvas canvas = page.getCanvas();

    // ================= TITLE =================
    canvas.drawText(category.getType()+" Report", xStart, y, titlePaint);
    y += 25;

    canvas.drawText("Title : " + category.getTitle(), xStart, y, textPaint);
    y += 15;

    canvas.drawText("Type  : " + category.getType(), xStart, y, textPaint);
    y += 15;

    canvas.drawText(
            "Date  : " +
                    new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date()),
            xStart, y, textPaint
    );
    y += 30;

       // ================= TOTAL SUMMARY =================
   String[] sums = category.getWorkSums();
   if (sums != null && sums.length >= 4) {

    y += 5;

    Paint sumPaint = new Paint();
    sumPaint.setTextSize(11);
    sumPaint.setFakeBoldText(true);

    canvas.drawText(
            "Total : " + sums[0]
                    + " | " + sums[1]
                    + " | " + sums[2]
                    + " | " + sums[3],
            xStart,
            y,
            sumPaint
    );

    y += 20;
  }

        
        
    // ================= DATE-WISE GROUP =================
    for (GroupedWorkModel group : category.getGroupedWorks()) {

        // ---------- PAGE BREAK ----------
        if (y > pageHeight - 80) {
            canvas.drawText("Page " + pageNo, pageWidth - 80, pageHeight - 20, textPaint);
            pdf.finishPage(page);

            pageNo++;
            page = pdf.startPage(
                    new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNo).create());
            canvas = page.getCanvas();
            y = yStart;
        }

        // ===== DATE HEADER =====
     canvas.drawText("Date : " + group.getDate(), xStart, y, datePaint);
     y += 15;

       // ===== DATE-WISE SUM =====
     String[] sumss = group.getGroupedWorkSums();
    if (sumss != null && sumss.length >= 4) {

    Paint sumPaint = new Paint();
    sumPaint.setTextSize(10);
    sumPaint.setFakeBoldText(true);

    canvas.drawText(
                    sumss[0]
                    + " | " + sumss[1]
                    + " | " + sumss[2]
                    + " | " + sumss[3],
            xStart,
            y,
            sumPaint
    );

    y += 12;
}

// ===== SEPARATOR =====
canvas.drawLine(xStart, y, pageWidth - xStart, y, linePaint);
y += 8;


            
            
            
        // ---------- TABLE HEADER ----------
        y = drawHeader(canvas, headers, widthsPx, xStart, y, headerPaint);

        // ---------- ROWS ----------
        for (WorkModel work : group.getWorks()) {

            int x = xStart;
            int maxRowHeight = 0;

            for (int i = 0; i < headers.size(); i++) {
                String value = work.getByTitle(headers.get(i));

                int cellHeight = drawWrappedText(
                        canvas,
                        value,
                        x,
                        y,
                        widthsPx[i],
                        textPaint
                );

                maxRowHeight = Math.max(maxRowHeight, cellHeight);
                x += widthsPx[i];
            }

            y += maxRowHeight + 6;

            // ---------- PAGE BREAK INSIDE TABLE ----------
            if (y > pageHeight - 40) {

                canvas.drawText("Page " + pageNo, pageWidth - 80, pageHeight - 20, textPaint);
                pdf.finishPage(page);

                pageNo++;
                page = pdf.startPage(
                        new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNo).create());
                canvas = page.getCanvas();
                y = yStart;

                // repeat date + header
                canvas.drawText("Date : " + group.getDate(), xStart, y, datePaint);
                y += 15;
                canvas.drawLine(xStart, y, pageWidth - xStart, y, linePaint);
                y += 8;

                y = drawHeader(canvas, headers, widthsPx, xStart, y, headerPaint);
            }
        }
            
            
            

        y += 12;
    }

    // ================= FOOTER =================
    canvas.drawText("Page " + pageNo, pageWidth - 80, pageHeight - 20, textPaint);
    pdf.finishPage(page);

    // ================= SAVE TO DOCUMENTS =================
    String fileName =
            category.getTitle().replace(" ", "_")
                    + "_" + System.currentTimeMillis() + ".pdf";

    savePdfToDocuments(context, pdf, fileName);
   }


   private void savePdfToDocuments(Context context, PdfDocument pdf, String fileName) {

    ContentValues values = new ContentValues();
    values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
    values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
    values.put(
            MediaStore.MediaColumns.RELATIVE_PATH,
            Environment.DIRECTORY_DOCUMENTS + "/HisabPDF"
    );

    Uri uri = context.getContentResolver()
            .insert(MediaStore.Files.getContentUri("external"), values);

    try {
        OutputStream os = context.getContentResolver().openOutputStream(uri);
        pdf.writeTo(os);
        pdf.close();
        os.close();

        Toast.makeText(
                context,
                "PDF Saved in Documents/HisabPDF",
                Toast.LENGTH_LONG
        ).show();

    } catch (Exception e) {
        e.printStackTrace();
        Toast.makeText(context, "PDF Save Failed", Toast.LENGTH_SHORT).show();
    }
   }

    
    
    
    
   private int drawWrappedText(
        Canvas canvas,
        String text,
        int x,
        int y,
        int width,
        Paint paint
) {
    if (text == null) text = "";

    TextPaint textPaint = new TextPaint(paint);

    StaticLayout layout = StaticLayout.Builder
            .obtain(text, 0, text.length(), textPaint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2, 1f)
            .setIncludePad(false)
            .build();

    canvas.save();
    canvas.translate(x, y);
    layout.draw(canvas);
    canvas.restore();

    return layout.getHeight();
  }

    
   private int drawHeader(
        Canvas canvas,
        List<String> headers,
        int[] widthsPx,
        int xStart,
        int y,
        Paint headerPaint
) {
    int x = xStart;
    int maxH = 0;

    for (int i = 0; i < headers.size(); i++) {
        int h = drawWrappedText(
                canvas,
                headers.get(i),
                x,
                y,
                widthsPx[i],
                headerPaint
        );
        maxH = Math.max(maxH, h);
        x += widthsPx[i];
    }
    return y + maxH + 8;
  }


   
    
    
   private int[] fitWidthsToPage(int[] widthsPx, int pageWidth, int xStart) {

    int usableWidth = pageWidth - (xStart * 2);
    int total = 0;

    for (int w : widthsPx) total += w;

    if (total <= usableWidth) return widthsPx;

    float scale = (float) usableWidth / total;
    int[] scaled = new int[widthsPx.length];

    for (int i = 0; i < widthsPx.length; i++) {
        scaled[i] = (int) (widthsPx[i] * scale);
    }
    return scaled;
  }


  private int[] getWidthsByCategory(String title, Context context) {

    int[] dp;

    switch (title) {
        case "Land Hisab": dp = landwidthsDp; break;
        case "Trip Hisab": dp = tripwidthsDp; break;
        case "Contract Hisab": dp = contractwidthsDp; break;
        case "Monthely Hisab": dp = monthewidthsDp; break;
        case "Hour Hisab": dp = hourwidthsDp; break;
        case "Billing Hisab": dp = billingwidthsDp; break;
        case "Payment Hisab": dp = paymentwidthsDp; break;
        case "Spend_Profit Hisab": dp = spend_profitwidthsDp; break;
        case "Bill_Payment Hisab": dp = BillPaymentWidthsDp; break;
        default: dp = new int[]{120};
    }

    int[] px = new int[dp.length];
    for (int i = 0; i < dp.length; i++) {
        px[i] = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp[i],
                context.getResources().getDisplayMetrics()
        );
    }
    return px;
  }



    
    
    
    
   
   private void showEditCategoryDialog(
        Context context,
        CategoryModel category,
        int position) {

    DBHelper db = new DBHelper(context);

    LinearLayout root = new LinearLayout(context);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(40, 30, 40, 10);

    EditText etType = new EditText(context);
    etType.setHint("Category Type");
    etType.setText(category.getType());

    root.addView(etType);

    AlertDialog dialog = new AlertDialog.Builder(context)
            .setTitle("Edit Category")
            .setView(root)
            .setPositiveButton("Update", null) // 🔥 override later
            .setNegativeButton("Cancel", null)
            .create();

    dialog.show();

    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> {

                String newType = etType.getText().toString().trim();

                if (newType.isEmpty()) {
                    Toast.makeText(context,
                            "Category type cannot be empty",
                            Toast.LENGTH_SHORT).show();
                    return; // ❌ dialog open rahega
                }

                int rows = db.updateCategoryType(category.getId(), newType);
                if (rows > 0) {
                category.setType(newType);
                notifyItemChanged(position);
                dialog.dismiss();
                } else {
                Toast.makeText(context,
                "Update failed",
                 Toast.LENGTH_SHORT).show();
                }


                notifyItemChanged(position);
                dialog.dismiss(); // ✅ manually close
            });
   }


        private void confirmDeleteCategory(
        Context context,
        CategoryModel category,
        int position) {
        DBHelper db = new DBHelper(context);
        new AlertDialog.Builder(context)
            .setTitle("Delete Category")
            .setMessage("All work under this category will be deleted. Continue?")
            .setPositiveButton("Delete", (dialog, which) -> {
                db.deleteCategoryWithWork(category.getId());
                list.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, list.size());

                db.setCustomerSum(customerModel);
                if (workChangedListenerr != null) workChangedListenerr.onWorkChanged(2,1);
                Toast.makeText(context, "Category deleted "+list.size(),Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
        }

    
     
     
    
    
    @Override
    public int getItemCount() {
    return list.size();
    }

    
   
    
    static class CategoryVH extends RecyclerView.ViewHolder {
        TextView categoryName;
        TextView categoryTotal;
        RecyclerView rvGroupedWork;
        ImageView btnAddWork;
        LinearLayout headerContainer;
        
        CategoryVH(View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.categoryName);
            categoryTotal = itemView.findViewById(R.id.categoryTotal);
            headerContainer = itemView.findViewById(R.id.headerContainerr);
            btnAddWork = itemView.findViewById(R.id.btnAddWork);
            rvGroupedWork = itemView.findViewById(R.id.rvGroupedWork);
        }
    }
    
    
    
    
    
    
   private void calculateAll(
        String categoryTitle,
        Map<String, EditText> inputMap,
        Map<String, TextView> textViewMap
    ) {
    
    switch (categoryTitle) {

        // ================= LAND =================
        case "Land Hisab": {
            String landStm = getVal(inputMap, "LandStatement");
            int perBigha = getInt(inputMap, "PerBigha");
            String billDetails = getVal(inputMap, "BillDetails");
            String paidDetails = getVal(inputMap, "PaidDetails");

            int kata = 0;
            int bill = 0;
            int paid = 0;
            int due = 0;
            try {
            kata = Integer.parseInt(eValute(landStm));
            bill = ((perBigha/20)*kata)+Integer.parseInt(eValute(billDetails));
            paid = Integer.parseInt(eValute(paidDetails));
            due = bill - paid;    
            } catch (ScriptException e) {
            e.printStackTrace();
            kata = 0;
            bill = 0;
            paid = 0;
            due = 0;
            }
            setText(textViewMap, "Kata", kata+"");
            setText(textViewMap, "Bigha", numTojomi(kata)+"K");
            setText(textViewMap, "Bill", bill+"");
            setText(textViewMap, "Paid", paid+"");
            setText(textViewMap, "Due", due+"");

            break;
        }

        // ================= TRIP =================
        case "Trip Hisab": {
            String tripStm = getVal(inputMap, "TripStatement");
            int perTrip = getInt(inputMap, "PerTrip");
            String billDetails = getVal(inputMap, "BillDetails");
            String paidDetails = getVal(inputMap, "PaidDetails");

            int trip = 0;
            int bill = 0;
            int paid = 0;
            int due = 0;
            try {
            trip = Integer.parseInt(eValute(tripStm));
            bill = (perTrip*trip)+Integer.parseInt(eValute(billDetails));
            paid = Integer.parseInt(eValute(paidDetails));
            due = bill - paid;    
            } catch (ScriptException e) {
            e.printStackTrace();
            trip = 0;
            bill = 0;
            paid = 0;
            due = 0;
            }
            setText(textViewMap, "Trip", trip+"");
            setText(textViewMap, "Bill", bill+"");
            setText(textViewMap, "Paid", paid+"");
            setText(textViewMap, "Due", due+"");
            
            break;
        }

        // ================= HOUR ==================
        case "Hour Hisab": {
            double totalMin = getDouble(inputMap, "TotalMin");
            double perHour = getDouble(inputMap, "PerHour");

            

            //setText(textViewMap, "TotalTime", String.format(Locale.getDefault(), "%.2f Hr", totalHour));
            break;
        }

        // ================= CONTRACT =================
        case "Contract Hisab": {
            
            break;
        }

        // ================= MONTHLY =================
        case "Monthely Hisab": {
            String detailsDay = getVal(inputMap, "Details");
            String StartDate = getVal(inputMap, "StartDate");
            String EndDate = getVal(inputMap, "EndDate");
            
            String billDetails = getVal(inputMap, "BillDetails");
            String paidDetails = getVal(inputMap, "PaidDetails");

            String ymd="";
            int day = 0;
            int tdays = 0;
            int PerMonth = 0;
            float mbill = 0;
            float bill = 0;
            float paid = 0;
            float due = 0;
                
            try {
            day = Integer.parseInt(eValute(detailsDay));
            ymd = getExactDurationYMDWithExtra(StartDate, EndDate, day);
            tdays=Integer.parseInt(convertToTotalDays(ymd));
            PerMonth = getInt(inputMap, "PerMonth");
            mbill = Float.parseFloat(calculateBillFromYMD(ymd, PerMonth));
            
            bill = mbill + Float.parseFloat(eValute(billDetails));
            paid = Float.parseFloat(eValute(paidDetails));
            due = bill - paid;    
            } catch (ScriptException e) {
            e.printStackTrace();
            bill = 0;
            paid = 0;
            due = 0;
            }
            setText(textViewMap, "TotalDay", tdays+"");
            setText(textViewMap, "TotalYMD", ymd);
            setText(textViewMap, "Bill", bill+"");
            setText(textViewMap, "Paid", paid+"");
            setText(textViewMap, "Due", due+"");
            break;
        }
            
          case "Billing Hisab": {
            String billDetails = getVal(inputMap, "BillDetails");
            String paidDetails = getVal(inputMap, "PaidDetails");

            int bill = 0;
            int paid = 0;
            int due = 0;
            try {
            
            bill = Integer.parseInt(eValute(billDetails));
            paid = Integer.parseInt(eValute(paidDetails));
            due = bill - paid;    
            } catch (ScriptException e) {
            e.printStackTrace();
            bill = 0;
            paid = 0;
            due = 0;
            }
            setText(textViewMap, "Bill", bill+"");
            setText(textViewMap, "Paid", paid+"");
            setText(textViewMap, "Due", due+"");
            break;
        }
            
            
            
           case "Bill_Payment Hisab": {
            String billDetails = getVal(inputMap, "BillDetails");
            String spendDetails = getVal(inputMap, "SpendDetails");
            String paidDetails = getVal(inputMap, "PaidDetails");

            int bill = 0;
            int currentBill = 0;
            int spend = 0;
            int paid = 0;
            int due = 0;
            try {
            
            currentBill = Integer.parseInt(eValute(billDetails));
            spend = Integer.parseInt(eValute(spendDetails));
            paid = Integer.parseInt(eValute(paidDetails));
            bill = currentBill-spend;
            due = bill - paid;    
            } catch (ScriptException e) {
            e.printStackTrace();
            bill = 0;
            currentBill = 0;
            spend = 0;
            paid = 0;
            due = 0;
            }
            setText(textViewMap, "Bill", bill+"");
            setText(textViewMap, "CurrentBill", currentBill+"");
            setText(textViewMap, "Spend", spend+"");
            setText(textViewMap, "Paid", paid+"");
            setText(textViewMap, "Due", due+"");
            break;
        }
            
            
            
        case "Payment Hisab": {
            String paidDetails = getVal(inputMap, "PaidDetails");
            int paid = 0;
            try {
            paid = Integer.parseInt(eValute(paidDetails));
            } catch (ScriptException e) {
            e.printStackTrace();
            paid = 0;
            }
            setText(textViewMap, "Paid", paid+"");
            break;
        }
            
           // ================= MONTHLY =================
        case "Spend_Profit Hisab": {
            String AmountDetails = getVal(inputMap, "AmountDetails");
            String SpendDetails = getVal(inputMap, "SpendDetails");
            String CashoutDetails = getVal(inputMap, "CashoutDetails");
            
            float amount = 0;
            float spend = 0;
            float profit = 0;
            float cashout = 0;
            float credit = 0;
                
            try {
            amount = Integer.parseInt(eValute(AmountDetails));
            spend = Integer.parseInt(eValute(SpendDetails));
            cashout = Integer.parseInt(eValute(CashoutDetails));
            profit = amount - spend; 
            credit = profit - cashout; 
            } catch (ScriptException e) {
            e.printStackTrace();
            profit = 0;
            credit = 0;
            }
            setText(textViewMap, "Amount", amount+"");
            setText(textViewMap, "Spend", spend+"");
            setText(textViewMap, "Profit", profit+"");
            setText(textViewMap, "Cashout", cashout+"");
            setText(textViewMap, "Credit", credit+"");
            break;
        }
    }

  }
    
    
    

   public String getExactDurationYMDWithExtra(String startDateStr, String endDateStr, int extraDays) {
    try {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date startDate = sdf.parse(startDateStr);
        Date endDate = sdf.parse(endDateStr);

        if (endDate.before(startDate)) return "0-0-0";

        Calendar startCal = Calendar.getInstance();
        Calendar endCal = Calendar.getInstance();
        startCal.setTime(startDate);
        endCal.setTime(endDate);

        int years = endCal.get(Calendar.YEAR) - startCal.get(Calendar.YEAR);
        int months = endCal.get(Calendar.MONTH) - startCal.get(Calendar.MONTH);
        int days = endCal.get(Calendar.DAY_OF_MONTH) - startCal.get(Calendar.DAY_OF_MONTH);

        // Adjust days
        if (days < 0) {
            months -= 1;
            Calendar tempCal = (Calendar) startCal.clone();
            tempCal.add(Calendar.MONTH, months + 1);
            days = endCal.get(Calendar.DAY_OF_MONTH) +
                   tempCal.getActualMaximum(Calendar.DAY_OF_MONTH) -
                   tempCal.get(Calendar.DAY_OF_MONTH);
        }

        // Adjust months
        if (months < 0) {
            years -= 1;
            months += 12;
        }

        // Add or subtract extraDays
        while (extraDays != 0) {
            if (extraDays > 0) {
                days += 1;
                extraDays -= 1;
            } else if (extraDays < 0) {
                if (days > 0) {
                    days -= 1;
                    extraDays += 1;
                } else if (months > 0) {
                    months -= 1;
                    Calendar temp = Calendar.getInstance();
                    temp.set(startCal.get(Calendar.YEAR) + years, startCal.get(Calendar.MONTH) + months, 1);
                    days = temp.getActualMaximum(Calendar.DAY_OF_MONTH) - 1;
                    extraDays += 1;
                } else if (years > 0) {
                    years -= 1;
                    months = 11;
                    Calendar temp = Calendar.getInstance();
                    temp.set(startCal.get(Calendar.YEAR) + years, startCal.get(Calendar.MONTH) + months, 1);
                    days = temp.getActualMaximum(Calendar.DAY_OF_MONTH) - 1;
                    extraDays += 1;
                } else {
                    // Duration already zero
                    days = 0;
                    months = 0;
                    years = 0;
                    break;
                }
            }
        }

        return years + "-" + months + "-" + days;

    } catch (Exception e) {
        e.printStackTrace();
        return "0-0-0";
    }
   }
    
   public String calculateBillFromYMD(String ymd, int billPerMonth) {
    try {
        // Split string by '-'
        String[] parts = ymd.split("-");

        if (parts.length != 3) {
            throw new IllegalArgumentException("0");
        }

        int years = Integer.parseInt(parts[0].trim());
        int months = Integer.parseInt(parts[1].trim());
        int days = Integer.parseInt(parts[2].trim());

        if (years < 0 || months < 0 || days < 0 || billPerMonth < 0) {
            throw new IllegalArgumentException("0");
        }

        // Convert all into total months
        int totalMonths = (years * 12) + months;

        // Days ko fraction of month assume karenge (30 days = 1 month)
        float extraMonth = days / 30f;

        float finalMonths = totalMonths + extraMonth;

        // Bill calculation
        float totalBill = finalMonths * billPerMonth;

        // Return with 2 decimal places
        return String.format("%.2f", totalBill);

    } catch (Exception e) {
        e.printStackTrace();
        return "0";
    }
   }
    
   public String convertToTotalDays(String ymd) {
    try {
        // Split string by '-'
        String[] parts = ymd.split("-");

        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid format, use y-m-d");
        }

        int years = Integer.parseInt(parts[0].trim());
        int months = Integer.parseInt(parts[1].trim());
        int days = Integer.parseInt(parts[2].trim());

        if (years < 0 || months < 0 || days < 0) {
            throw new IllegalArgumentException("Values cannot be negative");
        }

        // Convert into days (1 year = 365, 1 month = 30)
        int totalDays = (years * 365) + (months * 30) + days;

        return String.valueOf(totalDays);

    } catch (Exception e) {
        e.printStackTrace();
        return "0";
    }
   }
    
   public String convertDaysToYMD(int totalDays) {
    try {
        if (totalDays < 0) {
            throw new IllegalArgumentException("Total days cannot be negative");
        }

        int years = totalDays / 365;
        int remainingDays = totalDays % 365;

        int months = remainingDays / 30;
        int days = remainingDays % 30;

        return years + "-" + months + "-" + days;

    } catch (Exception e) {
        e.printStackTrace();
        return "0-0-0";
    }
   }
    
    
    
   
    
   private int getInt(Map<String, EditText> map, String key) {
    if (map.get(key) == null) return 0;
    String v = map.get(key).getText().toString();
    return v.isEmpty() ? 0 : Integer.parseInt(v);
    }

   private double getDouble(Map<String, EditText> map, String key) {
    if (map.get(key) == null) return 0;
    String v = map.get(key).getText().toString();
    return v.isEmpty() ? 0 : Double.parseDouble(v);
    }

private double getDoubleText(Map<String, TextView> map, String key) {
    if (!map.containsKey(key)) return 0;
    String v = map.get(key).getText().toString();
    return v.isEmpty() ? 0 : Double.parseDouble(v);
}

private void setText(Map<String, TextView> map, String key, String val) {
    if (map.containsKey(key)) {
        map.get(key).setText(String.valueOf(val));
    }
}

private String getVal(Map<String, EditText> map, String key) {
    return map.get(key) == null ? "0" : map.get(key).getText().toString();
}

   abstract class SimpleTextWatcher implements TextWatcher {
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
    public void onTextChanged(CharSequence s, int start, int before, int count) {}
}

    
   

   private String getEditVal(Map<String, EditText> map, String key) {
    EditText et = map.get(key);
    return et == null ? "0" : et.getText().toString().trim();
   }

   private String getTextVal(Map<String, TextView> map, String key) {
    TextView tv = map.get(key);
    return tv == null ? "0" : tv.getText().toString().trim();
   }
    
    
    
    
    
    
    
    

   public void showUpdateWorkDialog(
        Context context,
        CategoryModel categoryModel,
        WorkModel work,
        CustomerModel customerModel,
        int catPos,
        WorkAdapter workAdapter
        )
    {
    ScrollView scroll = new ScrollView(context);
    LinearLayout root = new LinearLayout(context);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(40,30,40,30);
    scroll.addView(root);

    Map<String, EditText> editMap = new LinkedHashMap<>();
    Map<String, TextView> textMap = new LinkedHashMap<>();

    // DATE
    EditText etDate = new EditText(context);
    etDate.setText(work.getDate());
    etDate.setFocusable(false);
    etDate.setOnClickListener(v -> showDatePicker(context, etDate));
    root.addView(etDate);

    List<String> headers = getHeadersByCategory(categoryModel.getTitle());

    List<String> readonly = Arrays.asList(
         "Amount",
        "TotalDay",
        "TotalMin",
        "TotalYMD",
        "TotalTime",
        "Kata",
        "Bigha",
        "Trip",
        "Bill",
        "CurrentBill",
        "Paid",
        "Due",
            "Spend",
            "Profit",
            "Cashout",
            "Credit"
    );

    for (String h : headers) {
        TextView label = new TextView(context);
        label.setText(h);
        label.setTypeface(null, Typeface.BOLD);
        root.addView(label);
        String oldVal = work.getByTitle(h);

        if (readonly.contains(h)) {
            TextView tv = new TextView(context);
            tv.setText(oldVal);
            tv.setPadding(20,20,20,20);
            tv.setBackgroundResource(android.R.drawable.editbox_background);
            root.addView(tv);
            textMap.put(h, tv);
        } else {
        EditText et = new EditText(context);
        et.setText(oldVal);
        et.setHint("Enter " + h);
        et.setPadding(20,20,20,20);

        if (h.equals("PerBigha") || h.equals("PerTrip") || h.equals("PerMonth")) {
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        }
                
        // 🔥 StartDate / EndDate → DatePicker
        if (h.equals("StartDate") || h.equals("EndDate")) {
        et.setFocusable(false);
        et.setClickable(true);

        et.setOnClickListener(v -> showDatePicker(context, et));
        }

        root.addView(et);
        editMap.put(h, et);

        et.addTextChangedListener(new SimpleTextWatcher() {
        @Override
        public void afterTextChanged(android.text.Editable s) {
        calculateAll(categoryModel.getTitle(), editMap, textMap);
        }
        });
        }
        }
            new AlertDialog.Builder(context)
        .setTitle("Update Work")
        .setView(scroll)
        .setPositiveButton("Update", (d, w) -> {

            work.setDate(etDate.getText().toString());

            for (String k : editMap.keySet())
                work.setByTitle(k, editMap.get(k).getText().toString());

            for (String k : textMap.keySet())
                work.setByTitle(k, textMap.get(k).getText().toString());

            DBHelper db = new DBHelper(context);

            String category = categoryModel.getTitle();

            // 🔥 IMPORTANT FIX
            if (category.equals("Spend_Profit Hisab")) {
                db.updateWork2(work.getId(), work);   // 👈 spend_profit table
            } else {
                db.updateWork(work.getId(), work);    // 👈 normal work table
            }

            // 🔥 recalc sums
            db.setCategorySum(categoryModel);
            db.setDateWorkSum(categoryModel);
            db.setCustomerSum(customerModel);

            // 🔥 refresh UI
            notifyItemChanged(catPos);
 
                
            if (workChangedListenerr != null)
                workChangedListenerr.onWorkChanged(2, 1);

        })
        .setNegativeButton("Cancel", null)
        .show();

     }

    
    
    
    
    
    
    

     public void showDeleteWorkDialog(
        Context context,
        CategoryModel categoryModel,
        WorkModel work,
        int catPos,
        CustomerModel customerModel
        ) {
         new AlertDialog.Builder(context)
        .setTitle("Delete Work?")
        .setMessage("Are you sure?")
        .setPositiveButton("Delete", (dialog, which) -> {

            DBHelper db = new DBHelper(context);

            boolean isSpendProfit =
                    categoryModel.getTitle().equals("Spend_Profit Hisab");

            // 🔥 1. DB delete (correct table)
            if (isSpendProfit) {
                db.deleteWork2(work.getId());
            } else {
                db.deleteWork(work.getId());
            }

            // 🔥 2. In-memory remove
            List<GroupedWorkModel> groups = categoryModel.getGroupedWorks();

            for (int g = 0; g < groups.size(); g++) {

                GroupedWorkModel group = groups.get(g);
                List<WorkModel> works = group.getWorks();

                for (int w = 0; w < works.size(); w++) {

                    if (works.get(w).getId() == work.getId()) {

                        works.remove(w);

                        if (works.isEmpty()) {
                            groups.remove(g);
                            notifyItemRemoved(g);   // remove date group
                        } else {
                            notifyItemChanged(g);   // refresh date group
                        }
                        break;
                    }
                }
            }

            // 🔥 3. Recalculate sums
            db.setCategorySum(categoryModel);
            db.setDateWorkSum(categoryModel);
            db.setCustomerSum(customerModel);

            notifyItemChanged(catPos);

            if (workChangedListenerr != null)
                workChangedListenerr.onWorkChanged(2, 1);
        })
        .setNegativeButton("Cancel", null)
        .show();

     }


    
   
    
   private void showAddWorkDialog(
        Context context,
        CategoryModel categoryModel,
        GroupedWorkAdapter groupedAdapter
    ) {
    ScrollView scroll = new ScrollView(context);
    LinearLayout root = new LinearLayout(context);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(40, 30, 40, 30);
    scroll.addView(root);

    Map<String, EditText> editMap = new LinkedHashMap<>();
    Map<String, TextView> textMap = new LinkedHashMap<>();

    // ================= DATE =================
    EditText etDate = new EditText(context);
    etDate.setFocusable(false);
    etDate.setText(getTodayDate());
    etDate.setOnClickListener(v -> showDatePicker(context, etDate));
    root.addView(etDate);

    // ================= HEADERS =================
    List<String> headers = getHeadersByCategory(categoryModel.getTitle());

    // calculated / readonly fields
    List<String> readonly = Arrays.asList(
        "Amount",
        "TotalDay",
        "TotalMin",
        "TotalYMD",
        "TotalTime",
        "Kata",
        "Bigha",
        "Trip",
        "Bill",
        "CurrentBill",
        "Paid",
        "Due",
            "Spend",
            "Profit",
            "Cashout",
            "Credit"
    );

    for (String h : headers) {

        if (h == null || h.trim().isEmpty())
            continue;

        // ---- label ----
        TextView label = new TextView(context);
        label.setText(h);
        label.setTypeface(null, Typeface.BOLD);
        label.setPadding(0, 20, 0, 5);
        root.addView(label);

        // ---- value ----
        if (readonly.contains(h)) {
            TextView tv = new TextView(context);
            tv.setText("0");
            tv.setPadding(20,20,20,20);
            tv.setBackgroundResource(android.R.drawable.editbox_background);
            root.addView(tv);
            textMap.put(h, tv);
        } else {
        EditText et = new EditText(context);
        et.setHint("Enter " + h);
        et.setPadding(20,20,20,20);

        if (h.equals("PerBigha") || h.equals("PerTrip") || h.equals("PerMonth")) {
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        }
                
        // 🔥 StartDate / EndDate → DatePicker
        if (h.equals("StartDate") || h.equals("EndDate")) {
        et.setFocusable(false);
        et.setClickable(true);

        et.setOnClickListener(v -> showDatePicker(context, et));
        }

        root.addView(et);
        editMap.put(h, et);

        et.addTextChangedListener(new SimpleTextWatcher() {
        @Override
        public void afterTextChanged(android.text.Editable s) {
            calculateAll(categoryModel.getTitle(), editMap, textMap);
        }
        });
        }

    }

    // ================= SAVE =================
    new AlertDialog.Builder(context)
        .setTitle("Add Work")
        .setView(scroll)
        .setPositiveButton("Save", (d, w) -> {

            // 🔥 1. create empty work
            WorkModel work = new WorkModel(
                    0,
                    etDate.getText().toString(),
                    "0","0","0","0","0","0",
                    "0","0","","0","0"
            );

            // 🔥 2. fill from inputs
            for (String k : editMap.keySet())
                work.setByTitle(k, editMap.get(k).getText().toString());

            for (String k : textMap.keySet())
                work.setByTitle(k, textMap.get(k).getText().toString());

            DBHelper db = new DBHelper(context);

            boolean isSpendProfit =
                    categoryModel.getTitle().equals("Spend_Profit Hisab");

            // 🔥 3. insert (ONE line logic)
            long id = isSpendProfit
                    ? db.insertWork2(categoryModel.getId(), work)
                    : db.insertWork(categoryModel.getId(), work);

            work.setId(id);  // 🔥 bas id set karo, naya object nahi

            // 🔥 4. in-memory grouping
            List<GroupedWorkModel> groups = categoryModel.getGroupedWorks();
            GroupedWorkModel target = null;

            for (GroupedWorkModel g : groups) {
                if (g.getDate().equals(work.getDate())) {
                    target = g;
                    break;
                }
            }

            if (target == null) {
                List<WorkModel> works = new ArrayList<>();
                works.add(work);
                groups.add(new GroupedWorkModel(work.getDate(), works));
            } else {
                target.getWorks().add(work);
            }

            // 🔥 5. update sums
            db.setCategorySum(categoryModel);
            db.setDateWorkSum(categoryModel);
            db.setCustomerSum(customerModel);

            notifyDataSetChanged();

            if (workChangedListenerr != null)
                workChangedListenerr.onWorkChanged(2, 1);
        })
        .setNegativeButton("Cancel", null)
        .show();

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

   

    
    
    
            public static String eValute(String txt) throws ScriptException{
            ScriptEngine engine = new ScriptEngineManager().getEngineByName("rhino");
            String ptrn1="`[^`]*`";
            String ptrn2="[^0-9.+( )*/-]";
        	boolean isNumeric;
	        String regex = "-?\\d+(\\.\\d+)?";		
        	if(txt == null) isNumeric = false;
        	else if(txt.replaceAll(ptrn1,"").replaceAll("[^0-9]", "").matches(regex)) isNumeric = true;
	        else isNumeric = false;	
            //String s=txt.replaceAll("[^0-9]", "true");
            String txt1;
            if(isNumeric){
            txt1=txt.replaceAll(ptrn1,"").replaceAll(ptrn2,"");
            }else{
            txt1="0";
            };
            
            String fixed = removeLastOperator(txt1);
            //Object txt2=engine.eval(fixed);
            String txt2 = String.valueOf((int) ((Number) engine.eval(fixed)).doubleValue());
            String txt3="0";
            if(txt1 != null && !txt1.trim().isEmpty())txt3 = txt2;
            return txt3;
            }
    
            public static String removeLastOperator(String expression) {
            //if (expression == null || expression.isEmpty()) return "0";
            // Trim whitespace
            expression = expression.trim();
            // Check if last character is an operator
            if (expression.matches(".*[+\\-*/]$")) {
            // Remove the last character
            expression = expression.substring(0, expression.length() - 1);
            }
            return expression;
            }
    
    
   public static String numTojomi(int num){
   int bgha = (num/20);
   int kta = num-(bgha*20);
   String jomi=bgha+"."+kta;
   return jomi;
   }
    
   

   private String getTodayDate() {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    return sdf.format(new Date());
   }


}


