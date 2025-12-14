package com.fiqri.uas;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTransactionActivity extends AppCompatActivity {

    private TextInputEditText etAmount, etDescription;
    private RadioGroup rgTransactionType, rgCategory;
    private RadioButton rbExpense, rbIncome, rbFood;
    private TextView tvSelectedDate;
    private MaterialCardView cardDatePicker;
    private CheckBox cbRecurring;
    private Button btnSave, btnCancel;
    private Toolbar toolbar;
    
    private DatabaseHelper dbHelper;
    private int transactionId = -1;
    private String selectedDate;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);
        
        initViews();
        setupToolbar();
        initializeDate();
        
        if (getIntent().hasExtra("TRANSACTION_ID")) {
            transactionId = getIntent().getIntExtra("TRANSACTION_ID", -1);
            isEditMode = true;
            loadTransactionData();
            toolbar.setTitle(getString(R.string.edit_transaction));
        }
        
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etAmount = findViewById(R.id.et_amount);
        etDescription = findViewById(R.id.et_description);
        rgTransactionType = findViewById(R.id.rg_transaction_type);
        rgCategory = findViewById(R.id.rg_category);
        rbExpense = findViewById(R.id.rb_expense);
        rbIncome = findViewById(R.id.rb_income);
        rbFood = findViewById(R.id.rb_food);
        tvSelectedDate = findViewById(R.id.tv_selected_date);
        cardDatePicker = findViewById(R.id.card_date_picker);
        cbRecurring = findViewById(R.id.cb_recurring);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
        
        dbHelper = new DatabaseHelper(this);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initializeDate() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(calendar.getTime());
        tvSelectedDate.setText(getString(R.string.today));
    }

    private void setupListeners() {
        cardDatePicker.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveTransaction());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(year, month, dayOfMonth);
                
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                selectedDate = sdf.format(selectedCalendar.getTime());
                
                updateDateDisplay(selectedCalendar);
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }

    private void updateDateDisplay(Calendar selectedCalendar) {
        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        
        if (isSameDay(selectedCalendar, today)) {
            tvSelectedDate.setText(getString(R.string.today));
        } else if (isSameDay(selectedCalendar, yesterday)) {
            tvSelectedDate.setText(getString(R.string.yesterday));
        } else {
            SimpleDateFormat displayFormat = new SimpleDateFormat("EEEE, dd MMM yyyy", new Locale("id", "ID"));
            tvSelectedDate.setText(displayFormat.format(selectedCalendar.getTime()));
        }
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private void loadTransactionData() {
        Transaction transaction = dbHelper.getTransactionById(transactionId);
        if (transaction != null) {
            etAmount.setText(String.valueOf(transaction.getAmount()));
            etDescription.setText(transaction.getDescription());
            
            if (transaction.getType().equals("Income")) {
                rbIncome.setChecked(true);
            } else {
                rbExpense.setChecked(true);
            }
            
            selectCategoryRadioButton(transaction.getCategory());
            
            selectedDate = transaction.getTransactionDate();
            updateDateDisplayFromString(selectedDate);
            
            cbRecurring.setChecked(transaction.getIsRecurring() == 1);
        }
    }

    private void selectCategoryRadioButton(String category) {
        switch (category) {
            case "Food":
                findViewById(R.id.rb_food).performClick();
                break;
            case "Transport":
                findViewById(R.id.rb_transport).performClick();
                break;
            case "Shopping":
                findViewById(R.id.rb_shopping).performClick();
                break;
            case "Entertainment":
                findViewById(R.id.rb_entertainment).performClick();
                break;
            case "Health":
                findViewById(R.id.rb_health).performClick();
                break;
            case "Other":
                findViewById(R.id.rb_other).performClick();
                break;
        }
    }

    private void updateDateDisplayFromString(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Calendar transactionDate = Calendar.getInstance();
            transactionDate.setTime(sdf.parse(dateStr));
            updateDateDisplay(transactionDate);
        } catch (Exception e) {
            e.printStackTrace();
            tvSelectedDate.setText(dateStr);
        }
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        
        if (!validateInput(amountStr, description)) {
            return;
        }
        
        int amount = Integer.parseInt(amountStr);
        String type = rbIncome.isChecked() ? "Income" : "Expense";
        String category = getSelectedCategory();
        int isRecurring = cbRecurring.isChecked() ? 1 : 0;
        
        if (isEditMode) {
            Transaction transaction = new Transaction(
                transactionId, type, category, amount, description, 
                selectedDate, isRecurring, null
            );
            dbHelper.updateTransaction(transaction);
            Toast.makeText(this, getString(R.string.transaction_updated), Toast.LENGTH_SHORT).show();
        } else {
            Transaction transaction = new Transaction(
                type, category, amount, description, selectedDate, isRecurring
            );
            dbHelper.addTransaction(transaction);
            Toast.makeText(this, getString(R.string.transaction_saved), Toast.LENGTH_SHORT).show();
        }
        
        finish();
    }

    private boolean validateInput(String amountStr, String description) {
        if (amountStr.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_amount), Toast.LENGTH_SHORT).show();
            etAmount.requestFocus();
            return false;
        }
        
        int amount = Integer.parseInt(amountStr);
        if (amount <= 0) {
            Toast.makeText(this, getString(R.string.error_invalid_amount), Toast.LENGTH_SHORT).show();
            etAmount.requestFocus();
            return false;
        }
        
        if (description.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_description), Toast.LENGTH_SHORT).show();
            etDescription.requestFocus();
            return false;
        }
        
        return true;
    }

    private String getSelectedCategory() {
        int selectedId = rgCategory.getCheckedRadioButtonId();
        
        if (selectedId == R.id.rb_food) {
            return "Food";
        } else if (selectedId == R.id.rb_transport) {
            return "Transport";
        } else if (selectedId == R.id.rb_shopping) {
            return "Shopping";
        } else if (selectedId == R.id.rb_entertainment) {
            return "Entertainment";
        } else if (selectedId == R.id.rb_health) {
            return "Health";
        } else {
            return "Other";
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
