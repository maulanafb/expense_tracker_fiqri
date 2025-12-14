package com.fiqri.uas;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TransactionAdapter.OnTransactionClickListener {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Transaction> transactionList;
    
    private TextView tvTotalIncome, tvTotalExpense, tvBalance, tvTransactionCount;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;
    private Chip chipAll, chipToday, chipWeek, chipMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        setupRecyclerView();
        setupFilters();
        loadTransactions();
        
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTransactionActivity.class);
            startActivity(intent);
        });
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_view_transactions);
        tvTotalIncome = findViewById(R.id.tv_total_income);
        tvTotalExpense = findViewById(R.id.tv_total_expense);
        tvBalance = findViewById(R.id.tv_balance);
        tvTransactionCount = findViewById(R.id.tv_transaction_count);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        fabAdd = findViewById(R.id.fab_add);
        chipAll = findViewById(R.id.chip_all);
        chipToday = findViewById(R.id.chip_today);
        chipWeek = findViewById(R.id.chip_week);
        chipMonth = findViewById(R.id.chip_month);
        
        dbHelper = new DatabaseHelper(this);
    }

    private void setupRecyclerView() {
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(this, transactionList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupFilters() {
        chipAll.setOnClickListener(v -> loadTransactions());
        chipToday.setOnClickListener(v -> filterToday());
        chipWeek.setOnClickListener(v -> filterThisWeek());
        chipMonth.setOnClickListener(v -> filterThisMonth());
    }

    private void loadTransactions() {
        transactionList = dbHelper.getAllTransactions();
        adapter.updateList(transactionList);
        updateSummary();
        updateEmptyState();
    }

    private void filterToday() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(Calendar.getInstance().getTime());
        transactionList = dbHelper.getTransactionsByDate(today, today);
        adapter.updateList(transactionList);
        updateTransactionCount();
        updateEmptyState();
    }

    private void filterThisWeek() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -7);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String startDate = sdf.format(cal.getTime());
        String endDate = sdf.format(Calendar.getInstance().getTime());
        
        transactionList = dbHelper.getTransactionsByDate(startDate, endDate);
        adapter.updateList(transactionList);
        updateTransactionCount();
        updateEmptyState();
    }

    private void filterThisMonth() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String startDate = sdf.format(cal.getTime());
        String endDate = sdf.format(Calendar.getInstance().getTime());
        
        transactionList = dbHelper.getTransactionsByDate(startDate, endDate);
        adapter.updateList(transactionList);
        updateTransactionCount();
        updateEmptyState();
    }

    private void updateSummary() {
        int totalIncome = dbHelper.getTotalIncome();
        int totalExpense = dbHelper.getTotalExpense();
        int balance = dbHelper.getBalance();
        
        tvTotalIncome.setText(formatCurrency(totalIncome));
        tvTotalExpense.setText(formatCurrency(totalExpense));
        tvBalance.setText(formatCurrency(balance));
        updateTransactionCount();
    }

    private void updateTransactionCount() {
        int count = transactionList.size();
        tvTransactionCount.setText(count + " " + getString(R.string.transactions));
    }

    private void updateEmptyState() {
        if (transactionList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private String formatCurrency(int amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return formatter.format(amount).replace("Rp", "Rp ");
    }

    @Override
    public void onTransactionClick(Transaction transaction) {
        Intent intent = new Intent(MainActivity.this, AddEditTransactionActivity.class);
        intent.putExtra("TRANSACTION_ID", transaction.getId());
        startActivity(intent);
    }

    @Override
    public void onTransactionLongClick(Transaction transaction) {
        new AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete))
            .setMessage(getString(R.string.confirm_delete))
            .setPositiveButton(getString(R.string.yes), (dialog, which) -> {
                dbHelper.deleteTransaction(transaction.getId());
                Toast.makeText(this, getString(R.string.transaction_deleted), Toast.LENGTH_SHORT).show();
                loadTransactions();
            })
            .setNegativeButton(getString(R.string.no), null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}