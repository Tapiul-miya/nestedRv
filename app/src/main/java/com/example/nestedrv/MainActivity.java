package com.example.nestedrv;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.InputType;

import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.MimeTypeMap;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;


public class MainActivity extends AppCompatActivity implements OnWorkChangedListenerr{ 

    RecyclerView customerRecycler;
    FloatingActionButton fabAddCustomer;

    DBHelper db;

    List<CustomerModel> customerList;
    CustomerAdapter customerAdapter;
    TextView tvTotalSummary;
    
    private LinearLayout buttonContainer;
    // Global variables maintain karein taaki state yaad rahe
    String currentSortColumn = "id";
    String currentOrder = "DESC";
    String lastSearchText = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        customerRecycler = findViewById(R.id.customerRecycler);
        fabAddCustomer = findViewById(R.id.fabAddCustomer);

        customerRecycler.setLayoutManager(new LinearLayoutManager(this));
        db = new DBHelper(this);

        
        // 🔥 LOAD DATA ONCE
        customerList = db.getAllCustomersWithData(lastSearchText, currentSortColumn, currentOrder);
        if (customerList == null) {
        customerList = new ArrayList<>();
        }
        // 🔥 IMPORTANT: class-level adapter initialize
        customerAdapter = new CustomerAdapter(customerList,this);
        customerRecycler.setAdapter(customerAdapter);
        
       Toolbar toolbar = findViewById(R.id.toolbar);
       setSupportActionBar(toolbar);

       tvTotalSummary = findViewById(R.id.tvTotalSummary);
 
       String[] total = db.getAllCustomerGrandTotal(lastSearchText);
       tvTotalSummary.setText(
        total[0] + " | " + total[1] + " | " + total[2]
       );

        
        

        buttonContainer = findViewById(R.id.buttonContainer);

    // List of Filters (Button Text | Database Column Name)
    String[][] filters = {
        {"All", "id"},
        {"Bill", "bill"},
        {"Paid", "paid"},
        {"Due", "due"}
    };

    setupDynamicFilters(filters);
        
        
        
        fabAddCustomer.setOnClickListener(v -> showAddCustomerDialog());
    }
    
    
    
    
   


    private void setupDynamicFilters(String[][] filters) {
    if (buttonContainer == null) return;
    buttonContainer.removeAllViews();

    int paddingPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics());

    for (String[] filter : filters) {
        final String label = filter[0];
        final String column = filter[1];

        androidx.appcompat.widget.AppCompatButton btn = new androidx.appcompat.widget.AppCompatButton(this);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setPadding(paddingPx, (int)(paddingPx*0.6), paddingPx, (int)(paddingPx*0.6));
        btn.setMinimumHeight(0);
        btn.setMinimumWidth(0);
        btn.setAllCaps(false);
        btn.setText(label);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 16, 0);
        btn.setLayoutParams(params);

        btn.setOnClickListener(v -> {
            // Logic: Agar wahi column hai toh Order badlo, varna naya column select karo
            if (currentSortColumn.equals(column)) {
                currentOrder = currentOrder.equals("DESC") ? "ASC" : "DESC";
            } else {
                currentSortColumn = column;
                currentOrder = "DESC"; // Default Newest first for new column
            }
            
            // 🔥 Data reload karein naye filters ke saath
            loadDataFromDb(lastSearchText, currentSortColumn, currentOrder);
            refreshButtonStyles();
        });

        btn.setTag(column);
        buttonContainer.addView(btn);
    }
    refreshButtonStyles();
    }

    private void refreshButtonStyles() {
    for (int i = 0; i < buttonContainer.getChildCount(); i++) {
        android.widget.Button btn = (android.widget.Button) buttonContainer.getChildAt(i);
        String column = (String) btn.getTag();

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(50f); // More rounded looks premium

        if (currentSortColumn.equals(column)) {
            shape.setColor(Color.parseColor("#6200EE")); 
            btn.setTextColor(Color.WHITE);
            
            // Arrow Icons handle karein
            int arrowIcon = currentOrder.equals("DESC") ? 
                android.R.drawable.arrow_down_float : android.R.drawable.arrow_up_float;
            btn.setCompoundDrawablesWithIntrinsicBounds(0, 0, arrowIcon, 0);
        } else {
            shape.setColor(Color.parseColor("#F5F5F5")); 
            btn.setTextColor(Color.DKGRAY);
            btn.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }
        btn.setBackground(shape);
    }
    }

    // Helper function jo aapki SQL method ko call karega
    private void loadDataFromDb(String search, String col, String ord) {
    List<CustomerModel> data = db.getAllCustomersWithData(search, col, ord);

    customerList.clear();
    customerList.addAll(data);

    customerAdapter.notifyDataSetChanged();

    customerRecycler.scrollToPosition(0); // 🔥 yahi missing tha
    }





    
    
    
    
    
    
    
    
    
    
    
    @Override
   public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.menu_main, menu);
    SearchView searchView = findViewById(R.id.searchView);

    searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
        @Override
        public boolean onQueryTextSubmit(String query) {
            loadCustomers(query);   // 🔥 filter + total
            return true;
        }

        @Override
        public boolean onQueryTextChange(String newText) {

            if (newText == null || newText.trim().isEmpty()) {
                // 🔥 empty search → full data + full total
                lastSearchText=null;
                customerList.clear();
                customerList.addAll(db.getAllCustomersWithData(lastSearchText, currentSortColumn, currentOrder));
                customerAdapter.notifyDataSetChanged();

                String[] total = db.getAllCustomerGrandTotal(null);
                tvTotalSummary.setText(
                        total[0] + " | " + total[1] + " | " + total[2]
                );
            } else {
                loadCustomers(newText);
            }

            return true;
        }
    });

    return true;
   }

    
    
   @Override
    public boolean onOptionsItemSelected(MenuItem item) {

    int id = item.getItemId();
        
       
    if (id == R.id.menu_pdf) {
        createPdf(); // PDF बनाने वाला फंक्शन कॉल करें
        return true;
    }

    else if (id == R.id.menu_exportToCSV) {
        exportToSQL(); // PDF बनाने वाला फंक्शन कॉल करें
        return true;
    }
        
    else if (id == R.id.menu_settings) {
        openFilePicker();
          // Toast.makeText(this, "Logout clicked", Toast.LENGTH_SHORT).show();
        return true;
    } 
        
    
        
       else if (id == R.id.menu_mesurestep) {
    ScrollView scrollView = new ScrollView(this);
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(60, 40, 60, 40);
    scrollView.addView(layout);

    // 1. Step Size Input
    TextView tvStep = new TextView(this);
    tvStep.setText("Step Size (ft):");
    layout.addView(tvStep);
    
    final EditText inputStepSize = new EditText(this);
    inputStepSize.setText("2.5");
    inputStepSize.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    layout.addView(inputStepSize);

    // 2. Width Section (Steps | Feet)
    TextView tvW = new TextView(this);
    tvW.setText("\nWidth (Steps | Feet):");
    layout.addView(tvW);
    
    LinearLayout wLayout = new LinearLayout(this);
    final EditText inputWStep = new EditText(this);
    inputWStep.setHint("Steps");
    inputWStep.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
    inputWStep.setInputType(InputType.TYPE_CLASS_NUMBER);
    
    final EditText inputWFeet = new EditText(this);
    inputWFeet.setHint("Feet");
    inputWFeet.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
    inputWFeet.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    
    wLayout.addView(inputWStep);
    wLayout.addView(inputWFeet);
    layout.addView(wLayout);

    // 3. Length Section (Steps | Feet)
    TextView tvL = new TextView(this);
    tvL.setText("\nLength (Steps | Feet):");
    layout.addView(tvL);
    
    LinearLayout lLayout = new LinearLayout(this);
    final EditText inputLStep = new EditText(this);
    inputLStep.setHint("Steps");
    inputLStep.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
    inputLStep.setInputType(InputType.TYPE_CLASS_NUMBER);
    
    final EditText inputLFeet = new EditText(this);
    inputLFeet.setHint("Feet");
    inputLFeet.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
    inputLFeet.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    
    lLayout.addView(inputLStep);
    lLayout.addView(inputLFeet);
    layout.addView(lLayout);

    // 4. Depth, Trolley & Price
    TextView tvD = new TextView(this);
    tvD.setText("\nDepth (ft):");
    layout.addView(tvD);
    final EditText inputDepth = new EditText(this);
    inputDepth.setHint("Depth in Feet");
    inputDepth.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    layout.addView(inputDepth);

    TextView tvT = new TextView(this);
    tvT.setText("Trolley Size (CFT):");
    layout.addView(tvT);
    final EditText inputTrolleySize = new EditText(this);
    inputTrolleySize.setText("90");
    inputTrolleySize.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    layout.addView(inputTrolleySize);

    TextView tvP = new TextView(this);
    tvP.setText("Price per Trolley:");
    layout.addView(tvP);
    final EditText inputPrice = new EditText(this);
    inputPrice.setHint("Price");
    inputPrice.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    layout.addView(inputPrice);

    final TextView resultView = new TextView(this);
    resultView.setTextSize(16);
    resultView.setPadding(0, 40, 0, 40);
    resultView.setLineSpacing(10, 1);
    layout.addView(resultView);

    // 5. Bi-directional Sync Logic
    inputWStep.addTextChangedListener(new TextWatcher() {
        public void afterTextChanged(Editable s) {
            try { if(inputWStep.hasFocus()) inputWFeet.setText(String.format("%.2f", Double.parseDouble(s.toString()) * Double.parseDouble(inputStepSize.getText().toString()))); } catch(Exception e){}
        }
        public void beforeTextChanged(CharSequence s, int start, int count, int after){}
        public void onTextChanged(CharSequence s, int start, int before, int count){}
    });
    inputWFeet.addTextChangedListener(new TextWatcher() {
        public void afterTextChanged(Editable s) {
            try { if(inputWFeet.hasFocus()) inputWStep.setText(String.valueOf((int)(Double.parseDouble(s.toString()) / Double.parseDouble(inputStepSize.getText().toString())))); } catch(Exception e){}
        }
        public void beforeTextChanged(CharSequence s, int start, int count, int after){}
        public void onTextChanged(CharSequence s, int start, int before, int count){}
    });
    inputLStep.addTextChangedListener(new TextWatcher() {
        public void afterTextChanged(Editable s) {
            try { if(inputLStep.hasFocus()) inputLFeet.setText(String.format("%.2f", Double.parseDouble(s.toString()) * Double.parseDouble(inputStepSize.getText().toString()))); } catch(Exception e){}
        }
        public void beforeTextChanged(CharSequence s, int start, int count, int after){}
        public void onTextChanged(CharSequence s, int start, int before, int count){}
    });
    inputLFeet.addTextChangedListener(new TextWatcher() {
        public void afterTextChanged(Editable s) {
            try { if(inputLFeet.hasFocus()) inputLStep.setText(String.valueOf((int)(Double.parseDouble(s.toString()) / Double.parseDouble(inputStepSize.getText().toString())))); } catch(Exception e){}
        }
        public void beforeTextChanged(CharSequence s, int start, int count, int after){}
        public void onTextChanged(CharSequence s, int start, int before, int count){}
    });

    // 6. Dialog Build
    AlertDialog.Builder builder = new AlertDialog.Builder(this);
    builder.setTitle("Land & Price Calculator");
    builder.setView(scrollView);
    builder.setPositiveButton("Calculate", null);
    builder.setNegativeButton("Close", null);

    final AlertDialog mDialog = builder.create();
    mDialog.show();

    // ৭. Calculate Button Action (Compact Version)
Button calcButton = mDialog.getButton(AlertDialog.BUTTON_POSITIVE);
calcButton.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        String wf = inputWFeet.getText().toString();
        String lf = inputLFeet.getText().toString();
        String df = inputDepth.getText().toString();
        String ts = inputTrolleySize.getText().toString();
        String pr = inputPrice.getText().toString();

        if (!wf.isEmpty() && !lf.isEmpty()) {
            double w = Double.parseDouble(wf);
            double l = Double.parseDouble(lf);
            double sqFeet = w * l;
            double kathaTotal = sqFeet / 720.0;

            StringBuilder res = new StringBuilder();
            res.append("Area: ").append(String.format("%.2f", sqFeet)).append(" Sq Ft");
            res.append("\nশতাংশ: ").append(String.format("%.2f", sqFeet / 435.6)).append(" ডেসিমেল");
            res.append("\nমোট কাঠা: ").append(String.format("%.2f", kathaTotal)).append(" কাঠা");
            res.append("\nবিঘা: ").append((int)(kathaTotal / 20)).append(" বিঘা ").append(String.format("%.2f", kathaTotal % 20)).append(" কাঠা");

            if (!df.isEmpty()) {
                double cft = sqFeet * Double.parseDouble(df);
                double tSize = ts.isEmpty() ? 80.0 : Double.parseDouble(ts);
                double totalTrolleyDecimal = cft / tSize;
                
                res.append("\nVolume: ").append(String.format("%.2f", cft)).append(" CFT");
                res.append("\nTrolley: ").append((int)totalTrolleyDecimal).append(" & ").append(String.format("%.2f", cft % tSize)).append(" cft");
                
                if (!pr.isEmpty()) {
                    res.append("\nPrice: ").append(String.format("%.2f", totalTrolleyDecimal * Double.parseDouble(pr))).append(" TK");
                }
            }
            
            // স্পেস কমানোর জন্য সেটিংস
            resultView.setLineSpacing(2, 1); // লাইনের গ্যাপ একদম কমিয়ে দেওয়া হলো
            resultView.setPadding(0, 20, 0, 10); 
            resultView.setText(res.toString());
            resultView.setTextColor(Color.BLUE);
            
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        }
    }
});

    return true;
   }



        
        
        
    else if (id == R.id.menu_mesurearea) {
            
    final Dialog dialog = new Dialog(this);
    dialog.setContentView(R.layout.dialog_measure_tool);
    // Dialog ki width screen ke hisaab se set karein
    dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
    dialog.show();

    // UI Elements
    final TextView tvTimer = dialog.findViewById(R.id.tvTimerDisplay);
    final EditText etL = dialog.findViewById(R.id.etLTime);
    final EditText etW = dialog.findViewById(R.id.etWTime);
    final EditText etKph = dialog.findViewById(R.id.etSpeed);
    final Button btnL = dialog.findViewById(R.id.btnLength);
    final Button btnW = dialog.findViewById(R.id.btnWidth);
    final Button btnCalc = dialog.findViewById(R.id.btnCalculate);
    final TextView tvRes = dialog.findViewById(R.id.tvFinalResult);

    // Timer Variables (Using Arrays to allow mutation inside Lambdas)
    final long[] startTime = {0L}, timeInMs = {0L}, timeSwapBuff = {0L}, updateTime = {0L};
    final Handler handler = new Handler();
    final boolean[] isRunning = {false}, isPaused = {false};
    final String[] currentMode = {"NONE"};

    // 🕒 LIVE TIMER THREAD
    final Runnable updateTimerThread = new Runnable() {
        @Override
        public void run() {
            timeInMs[0] = SystemClock.uptimeMillis() - startTime[0];
            updateTime[0] = timeSwapBuff[0] + timeInMs[0];
            
            int secs = (int) (updateTime[0] / 1000);
            int mins = secs / 60;
            secs = secs % 60;
            int milliseconds = (int) (updateTime[0] % 1000);
            
            tvTimer.setText(String.format("%02d:%02d:%03d", mins, secs, milliseconds));
            handler.postDelayed(this, 30);
        }
    };

    // ⚡ CLICK LISTENER (START / PAUSE / RESUME)
    View.OnClickListener timerClickListener = v -> {
        Button b = (Button) v;
        String mode = (v.getId() == R.id.btnLength) ? "L" : "W";

        if (!isRunning[0]) { 
            // START
            startTime[0] = SystemClock.uptimeMillis();
            handler.postDelayed(updateTimerThread, 0);
            isRunning[0] = true; isPaused[0] = false; currentMode[0] = mode;
            b.setText("PAUSE");
            b.setBackgroundColor(Color.parseColor("#FFC107")); // Yellow
            (mode.equals("L") ? btnW : btnL).setEnabled(false);
        } else if (!isPaused[0]) {
            // PAUSE
            timeSwapBuff[0] += timeInMs[0];
            handler.removeCallbacks(updateTimerThread);
            isPaused[0] = true;
            b.setText("RESUME");
            b.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
        } else {
            // RESUME
            startTime[0] = SystemClock.uptimeMillis();
            handler.postDelayed(updateTimerThread, 0);
            isPaused[0] = false;
            b.setText("PAUSE");
            b.setBackgroundColor(Color.parseColor("#FFC107"));
        }
    };

    // ⏹️ LONG CLICK (STOP & SAVE TO EDITTEXT)
    View.OnLongClickListener stopLongClickListener = v -> {
        if (isRunning[0]) {
            handler.removeCallbacks(updateTimerThread);
            
            // Total seconds calculation
            int totalSeconds = (int) (updateTime[0] / 1000);
            double minSecValue = (totalSeconds / 60) + ((totalSeconds % 60) / 100.0);

            if (currentMode[0].equals("L")) {
                etL.setText(String.format("%.2f", minSecValue));
                btnL.setText("START L");
                btnL.setBackgroundColor(Color.parseColor("#2196F3"));
            } else {
                etW.setText(String.format("%.2f", minSecValue));
                btnW.setText("START W");
                btnW.setBackgroundColor(Color.parseColor("#2196F3"));
            }

            // RESET ALL FOR NEXT SIDE
            isRunning[0] = false; isPaused[0] = false;
            startTime[0] = 0L; timeSwapBuff[0] = 0L; updateTime[0] = 0L;
            tvTimer.setText("00:00:000");
            btnL.setEnabled(true); btnW.setEnabled(true);
            return true;
        }
        return false;
    };

    btnL.setOnClickListener(timerClickListener);
    btnL.setOnLongClickListener(stopLongClickListener);
    btnW.setOnClickListener(timerClickListener);
    btnW.setOnLongClickListener(stopLongClickListener);

    // 🖩 CALCULATION LOGIC
    btnCalc.setOnClickListener(v -> {
    try {
        double L = Double.parseDouble(etL.getText().toString());
        double W = Double.parseDouble(etW.getText().toString());
        double KPH = Double.parseDouble(etKph.getText().toString());

        // 1. Sq. Ft. Calculation (Min.Sec logic)
        double fps = KPH * 0.911344; // 1 KPH = 0.911344 Feet per Second
        // Agar L = 0.24 ka matlab 0 minutes aur 24 seconds hai:
        double tLSec = ((int)L * 60) + Math.round((L * 100) % 100); 
        // Agar L = 0.24 ka matlab 0 minutes aur 24 seconds hai:
        double tWSec = ((int)W * 60) + Math.round((W * 100) % 100); 
          
                        
        double areaSqFt = (tLSec * fps) * (tWSec * fps);

        // 2. West Bengal Bigha-Katha Split (1 Bigha = 14,400 sq ft)
        double totalKathaDecimal = areaSqFt / 720.0;
        int bigha = (int) (totalKathaDecimal / 20);
        int remainingKatha = (int) Math.round(totalKathaDecimal % 20);

        // 3. --- TOTAL HARVESTING TIME CALCULATION (Based on Speed) ---
        // Maan lijiye Harvester ka Cutter 7 Feet chauda hai
        double cutterWidthFeet = 7.0; 
        
        // 1 Minute mein kitna Sq. Ft. kat-ta hai: (Feet per Second * 60) * Cutter Width
        double sqFtCoveredPerMinute = (fps * 60) * cutterWidthFeet;
        
        // Total Time = Total Area / Area covered per minute
        double totalMinutesNeeded = areaSqFt / sqFtCoveredPerMinute;
        
        int hHours = (int) (totalMinutesNeeded / 60);
        int hMins = (int) (totalMinutesNeeded % 60);
        int hSecs = (int) ((totalMinutesNeeded - (int)totalMinutesNeeded) * 60);

        // 4. Result Formatting
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
        StringBuilder sb = new StringBuilder();
        
        sb.append("Total Area: ").append(df.format(areaSqFt)).append(" Sq. Ft.\n");
        sb.append("Result: ").append(bigha).append(" Bigha ").append(remainingKatha).append(" Katha\n");
        sb.append("--------------------------\n");
        
        if (hHours > 0) {
            sb.append("Est. Harvest Time: ").append(hHours).append("h ").append(hMins).append("m ");
        } else {
            sb.append("Est. Harvest Time: ").append(hMins).append("m ").append(hSecs).append("s");
        }

        tvRes.setText(sb.toString());

    } catch (Exception e) {
        Toast.makeText(this, "Inputs check karein!", Toast.LENGTH_SHORT).show();
    }
});




    return true;
}






    return super.onOptionsItemSelected(item);
    }

    
    
// Helper Methods (Inhe Activity ke bahar ya utility class mein rakhen)
private double formatToMinSec(long millis) {
    int sec = (int) (millis / 1000);
    return (sec / 60) + ((sec % 60) / 100.0);
}

private String calculateAreaFromMinSec(double l, double w, double kph) {
    double fps = kph * 0.911344;
    double lTotalSec = ((int)l * 60) + Math.round((l - (int)l) * 100);
    double wTotalSec = ((int)w * 60) + Math.round((w - (int)w) * 100);
    double area = (lTotalSec * fps) * (wTotalSec * fps);
    return new java.text.DecimalFormat("#,###.##").format(area) + " Sq. Ft.";
}
    
    
    
    
   // SQL फ़ाइल चुनने के लिए Intent
    private void openFilePicker() {
    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT); // ACTION_GET_CONTENT से बेहतर है
    intent.addCategory(Intent.CATEGORY_OPENABLE);
    
    // SQL फ़ाइलों के लिए MIME टाइप ढूंढें
    String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension("sql");
    if (mimeType == null) mimeType = "application/sql"; // Fallback
    
    intent.setType(mimeType);
    
    startActivityForResult(intent, 101);
    }

@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
        Uri uri = data.getData();
        
        // फाइल का टाइप चेक करें (क्या यह sql या text है?)
        String type = getContentResolver().getType(uri);
        
        // अगर टाइप में 'sql' है या फाइल का रास्ता '.sql' पर खत्म हो रहा है
        if (type != null && (type.contains("sql") || type.contains("plain")) || uri.getPath().contains(".sql")) {
            importFromSQL(uri);
        } else {
            // अगर टाइप पता न चले तो भी इम्पोर्ट करने की कोशिश करें (User trust method)
            Toast.makeText(this, "Not Matching File", Toast.LENGTH_SHORT).show();
        }
    }
  }


    
    
   
    
    
    
    

    private void importFromSQL(Uri uri) {
    try {
        // फ़ाइल पढ़ने के लिए InputStream
        InputStream inputStream = getContentResolver().openInputStream(uri);
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        
        SQLiteDatabase sqlDb = db.getWritableDatabase();
        sqlDb.beginTransaction();

        try {
            // 1. पुराना डेटा डिलीट करें (सावधानी: यह सारा वर्तमान डेटा हटा देगा)
            sqlDb.delete("work", null, null);
            sqlDb.delete("category", null, null);
            sqlDb.delete("customer", null, null);

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().startsWith("INSERT")) {
                    sqlDb.execSQL(line); // SQL क्वेरी चलायें
                }
            }
            sqlDb.setTransactionSuccessful();
            Toast.makeText(this, "Data Restored Successfully!", Toast.LENGTH_SHORT).show();
        } finally {
            sqlDb.endTransaction();
            reader.close();
        }

        // 2. UI रिफ्रेश करें ताकि नया डेटा दिखने लगे
        customerList.clear();
        customerList.addAll(db.getAllCustomersWithData(lastSearchText, currentSortColumn, currentOrder));
        customerAdapter.notifyDataSetChanged();

    } catch (Exception e) {
        e.printStackTrace();
        Toast.makeText(this, "Import Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }
    }

    
    
   
    
   
   private void loadCustomers(String keyword) {
    lastSearchText = keyword; 
    List<CustomerModel> list = db.getAllCustomersWithData(lastSearchText, currentSortColumn, currentOrder);

    customerList.clear();
    customerList.addAll(list);
    customerAdapter.notifyDataSetChanged();

    String[] total = db.getAllCustomerGrandTotal(lastSearchText);
    tvTotalSummary.setText(
            total[0] + " | " + total[1] + " | " + total[2]
    );
   }


    
    // 🔥 CORE METHOD
    @Override
    public void onWorkChanged(int customerPos, int categoryPos) {
       // Toast.makeText(this, "test", Toast.LENGTH_SHORT).show();
       String[] total = db.getAllCustomerGrandTotal(null);
       // Result: "Bill 5000 | Paid 3000 | Due 2000"
       tvTotalSummary.setText(
        total[0] + " | " + total[1] + " | " + total[2]
       );
        // 🔥 sirf wahi customer row
        //customerAdapter.notifyItemChanged(customerPos);
    }

    
    
   


   
   private void createPdf() {
    PdfDocument document = new PdfDocument();
    Paint paint = new Paint();
    Paint boldPaint = new Paint();
    boldPaint.setFakeBoldText(true);

    int pageNumber = 1;
    // A4 Size Page
    PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pageNumber).create();
    PdfDocument.Page page = document.startPage(pageInfo);
    Canvas canvas = page.getCanvas();

    int x = 50, y = 50;

    // --- Header ---
    boldPaint.setTextSize(18f);
    canvas.drawText("Detailed Customer Report", x, y, boldPaint);
    y += 25;
    paint.setTextSize(10f);
    canvas.drawText("Date: 28-01-2026", x, y, paint);
    y += 20;
    canvas.drawLine(x, y, 550, y, paint); // Top Line
    y += 30;

    // --- MAIN CUSTOMER LOOP ---
    for (CustomerModel customer : customerList) {
        
        // पेज की लम्बाई चेक करें (Pagination)
        if (y > 750) {
            document.finishPage(page);
            pageNumber++;
            pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pageNumber).create();
            page = document.startPage(pageInfo);
            canvas = page.getCanvas();
            y = 50;
        }

        // 1. Customer Info
        boldPaint.setTextSize(13f);
        canvas.drawText("CUSTOMER: " + customer.getName().toUpperCase(), x, y, boldPaint);
        y += 18;
        paint.setTextSize(11f);
        canvas.drawText("Mobile: " + customer.getMobile() + " | Address: " + customer.getAddress(), x, y, paint);
        y += 20;

        // 2. Category Loop (Nested)
        for (CategoryModel category : customer.getCategories()) {
            paint.setFakeBoldText(true);
            canvas.drawText("  Category: " + category.getTitle() + " (" + category.getType() + ")", x + 20, y, paint);
            paint.setFakeBoldText(false);
            y += 20;

            // 3. Work Header
            paint.setTextSize(9f);
            canvas.drawText("    Date", x + 30, y, boldPaint);
            canvas.drawText("    Work/Desc", x + 120, y, boldPaint);
            canvas.drawText("Bill", x + 350, y, boldPaint);
            canvas.drawText("Paid", x + 420, y, boldPaint);
            canvas.drawText("Due", x + 490, y, boldPaint);
            y += 5;
            canvas.drawLine(x + 30, y, 550, y, paint);
            y += 15;

            // 4. Grouped Work List
            for (GroupedWorkModel group : category.getGroupedWorks()) {
                for (WorkModel work : group.getWorks()) {
                    
                    canvas.drawText(work.getDate(), x + 30, y, paint);
                    canvas.drawText(work.getCol3(), x + 120, y, paint);
                    canvas.drawText(work.getCol8(), x + 350, y, paint);
                    canvas.drawText(work.getCol10(), x + 420, y, paint);
                    canvas.drawText(work.getCol11(), x + 490, y, paint);
                    
                    y += 15;

                    // पेज भर जाने पर नया पेज
                    if (y > 780) {
                        document.finishPage(page);
                        pageNumber++;
                        pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pageNumber).create();
                        page = document.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = 50;
                    }
                }
            }
            
            // Category Summary (जो आपने DB में setWorkSums किया है)
            String[] catSum = category.getWorkSums();
            paint.setFakeBoldText(true);
            canvas.drawText("  Cat Total: " + catSum[0] + " | " + catSum[1] + " | " + catSum[2] + " | " + catSum[3], x + 30, y, paint);
            paint.setFakeBoldText(false);
            y += 30;
        }
        canvas.drawLine(x, y, 550, y, paint); // Customer Divider
        y += 25;
    }

    // --- GRAND TOTAL (Bottom of PDF) ---
    y += 10;
    String[] grandTotal = db.getAllCustomerGrandTotal(lastSearchText);
    boldPaint.setTextSize(14f);
    canvas.drawText("GRAND SUMMARY TOTAL", x, y, boldPaint);
    y += 20;
    canvas.drawText("Total Bill: " + grandTotal[0] + " | Total Paid: " + grandTotal[1] + " | Total Due: " + grandTotal[2], x, y, boldPaint);

    document.finishPage(page);

    // --- File Save ---
    saveFile(document);
    }

    private void saveFile(PdfDocument document) {
    String fileName = "Report_" + System.currentTimeMillis() + ".pdf";
    File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
    try {
        document.writeTo(new FileOutputStream(file));
        Toast.makeText(this, "PDF saved to Downloads", Toast.LENGTH_SHORT).show();
    } catch (IOException e) {
        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }
    document.close();
    }

    
    
    
    
   

   public void exportToSQL() {
    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
    File file = new File(downloadsDir, "Database_Backup.sql");

    try {
        FileWriter writer = new FileWriter(file);
        SQLiteDatabase dbb = db.getReadableDatabase();

        // 1. Customer Table का डेटा लिखें
        writeTableToSQL(writer, dbb, "customer");
        // 2. Category Table का डेटा लिखें
        writeTableToSQL(writer, dbb, "category");
        // 3. Work Table का डेटा लिखें
        writeTableToSQL(writer, dbb, "work");

        writer.flush();
        writer.close();
            
           writer.close();

       // यह लाइन Android को बताती है कि नई फाइल आई है, इसे इंडेक्स करो
       MediaScannerConnection.scanFile(this, new String[]{file.getAbsolutePath()}, null, null);
        Toast.makeText(this, "Backup saved: " + file.getName(), Toast.LENGTH_LONG).show();
    } catch (IOException e) {
        Toast.makeText(this, "Export Failed!", Toast.LENGTH_SHORT).show();
    }
   }

   private void writeTableToSQL(FileWriter writer, SQLiteDatabase db, String tableName) throws IOException {
    Cursor cursor = db.rawQuery("SELECT * FROM " + tableName, null);
    String[] columnNames = cursor.getColumnNames();

    while (cursor.moveToNext()) {
        StringBuilder sb = new StringBuilder();
        sb.append("INSERT INTO ").append(tableName).append(" (");
        
        // कॉलम के नाम जोड़ें
        for (int i = 0; i < columnNames.length; i++) {
            sb.append(columnNames[i]).append(i == columnNames.length - 1 ? "" : ",");
        }
        sb.append(") VALUES (");

        // वैल्यूज़ जोड़ें
        for (int i = 0; i < columnNames.length; i++) {
            String value = cursor.getString(i);
            if (value == null) {
                sb.append("NULL");
            } else {
                // सिंगल कोट (') को SQL में सुरक्षित करने के लिए डबल करें
                sb.append("'").append(value.replace("'", "''")).append("'");
            }
            sb.append(i == columnNames.length - 1 ? "" : ",");
        }
        sb.append(");\n");
        writer.write(sb.toString());
    }
    cursor.close();
    writer.write("\n"); // टेबल के बीच गैप के लिए
   }


    
    
   

/**
 * @param lTime Lambaai (e.g., 1.05 for 1 min 5 sec)
 * @param wTime Chodaai (e.g., 0.45 for 45 sec)
 * @param kph   Raftar (e.g., 5.33)
 */
private String calculateAreaFromMinSecc(double lTime, double wTime, double kph) {
    
    // 1. KPH ko Feet Per Second mein convert karna (1 KPH = 0.911344 ft/s)
    double fps = kph * 0.911344;

    // 2. Lambaai aur Chodaai ke Seconds nikalna
    double totalLSeconds = convertToSeconds(lTime);
    double totalWSeconds = convertToSeconds(wTime);

    // 3. Feet mein convert karna
    double lengthFt = totalLSeconds * fps;
    double widthFt = totalWSeconds * fps;

    // 4. Total Square Feet
    double totalSqFt = lengthFt * widthFt;

    DecimalFormat df = new DecimalFormat("#,###.##");
    return df.format(totalSqFt) + " Sq. Ft.";
}

/**
 * Decimal input (1.05) ko total seconds (65) mein badalne ka helper function
 */
   private double convertToSeconds(double time) {
    int minutes = (int) time; // Decimal se pehle ka hissa (e.g., 1)
    double seconds = (time - minutes) * 100; // Decimal ke baad ka hissa (e.g., 5)
    
    return (minutes * 60) + Math.round(seconds);
    }

    
    
    
    
    
    
    
   private void showAddCustomerDialog() {
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(50, 30, 50, 10);

    DBHelper db = new DBHelper(this);

    // ---- Name (With Suggestions) ----
    TextView tvName = new TextView(this);
    tvName.setText("Customer Name");
    layout.addView(tvName);

    AutoCompleteTextView etName = new AutoCompleteTextView(this);
    etName.setHint("Enter customer name");
    etName.setThreshold(1);
    List<String> allCustomerNames = db.getAllCustomerNames();
    etName.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, allCustomerNames));
    layout.addView(etName);

    // ---- Mobile ----
    TextView tvMobile = new TextView(this);
    tvMobile.setText("Mobile Number");
    layout.addView(tvMobile);

    EditText etMobile = new EditText(this);
    etMobile.setHint("Enter mobile number");
    etMobile.setInputType(InputType.TYPE_CLASS_PHONE);
    layout.addView(etMobile);

    // ---- Address (AutoCompleteTextView में बदला गया) ----
    TextView tvAddress = new TextView(this);
    tvAddress.setText("Address");
    layout.addView(tvAddress);
    AutoCompleteTextView etAddress = new AutoCompleteTextView(this);
    etAddress.setHint("Enter address");
    etAddress.setThreshold(1); // 1 अक्षर लिखते ही पुराने पते दिखेंगे
    // DB से यूनिक एड्रेस लाकर अडैप्टर सेट करें
    List<String> allAddresses = db.getAllCustomerAddresses(); 
    ArrayAdapter<String> addressAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, allAddresses);
    etAddress.setAdapter(addressAdapter);
    layout.addView(etAddress);

    new AlertDialog.Builder(this)
        .setTitle("Add New Customer")
        .setView(layout)
        .setPositiveButton("Add", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            
            if (name.isEmpty()) {
                Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
                return;
            }
            
            addNewCustomer(name, mobile, address);
        })
        .setNegativeButton("Cancel", null)
        .show();
   }

    
    
    
   

    // ================= INSERT CUSTOMER =================
    private void addNewCustomer(String name, String mobile, String address) {

        long id = db.insertCustomer(name, mobile, address);

        if (id != -1) {

            CustomerModel newCustomer =
                    new CustomerModel(id, name, mobile, address, new ArrayList<>());

            customerList.add(newCustomer);

            // 🔥 notify safely
            customerAdapter.notifyItemInserted(customerList.size() - 1);

            customerRecycler.scrollToPosition(customerList.size() - 1);

            Toast.makeText(this, "Customer added", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Insert failed", Toast.LENGTH_SHORT).show();
        }
    }
}
