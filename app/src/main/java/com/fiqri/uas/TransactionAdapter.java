package com.fiqri.uas;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private Context context;
    private List<Transaction> transactionList;
    private OnTransactionClickListener listener;

    public interface OnTransactionClickListener {
        void onTransactionClick(Transaction transaction);
        void onTransactionLongClick(Transaction transaction);
    }

    public TransactionAdapter(Context context, List<Transaction> transactionList, OnTransactionClickListener listener) {
        this.context = context;
        this.transactionList = transactionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);
        
        holder.tvDescription.setText(transaction.getDescription());
        String categoryIndo = getCategoryNameInIndonesian(transaction.getCategory());
        holder.tvCategoryDate.setText(categoryIndo + " • " + formatDate(transaction.getTransactionDate()));
        
        String formattedAmount = formatCurrency(transaction.getAmount());
        if (transaction.getType().equals("Expense")) {
            holder.tvAmount.setText("- " + formattedAmount);
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.expense_red));
        } else {
            holder.tvAmount.setText("+ " + formattedAmount);
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.income_green));
        }
        
        holder.tvCategoryIcon.setText(getCategoryIcon(transaction.getCategory()));
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTransactionClick(transaction);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onTransactionLongClick(transaction);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public void updateList(List<Transaction> newList) {
        this.transactionList = newList;
        notifyDataSetChanged();
    }

    private String formatCurrency(int amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return formatter.format(amount).replace("Rp", "Rp ");
    }

    private String formatDate(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(dateStr);
            
            Calendar today = Calendar.getInstance();
            Calendar yesterday = Calendar.getInstance();
            yesterday.add(Calendar.DAY_OF_YEAR, -1);
            Calendar transactionDate = Calendar.getInstance();
            transactionDate.setTime(date);
            
            if (isSameDay(transactionDate, today)) {
                return "Hari Ini";
            } else if (isSameDay(transactionDate, yesterday)) {
                return "Kemarin";
            } else {
                SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
                return displayFormat.format(date);
            }
        } catch (ParseException e) {
            e.printStackTrace();
            return dateStr;
        }
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private String getCategoryIcon(String category) {
        switch (category) {
            case "Food":
                return "🍔";
            case "Transport":
                return "🚗";
            case "Shopping":
                return "🛍️";
            case "Entertainment":
                return "🎮";
            case "Health":
                return "💊";
            default:
                return "📦";
        }
    }

    private String getCategoryNameInIndonesian(String category) {
        switch (category) {
            case "Food":
                return "Makanan";
            case "Transport":
                return "Transportasi";
            case "Shopping":
                return "Belanja";
            case "Entertainment":
                return "Hiburan";
            case "Health":
                return "Kesehatan";
            default:
                return "Lainnya";
        }
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryIcon, tvDescription, tvCategoryDate, tvAmount;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryIcon = itemView.findViewById(R.id.tv_category_icon);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvCategoryDate = itemView.findViewById(R.id.tv_category_date);
            tvAmount = itemView.findViewById(R.id.tv_amount);
        }
    }
}
