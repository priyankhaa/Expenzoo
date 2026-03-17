package com.financeapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.financeapp.R;
import com.financeapp.models.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private final Context context;
    private List<Transaction> transactions = new ArrayList<>();

    public TransactionAdapter(Context context) {
        this.context = context;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction txn = transactions.get(position);

        holder.tvCategory.setText(txn.getCategory());
        holder.tvNote.setText(txn.getNote().isEmpty() ? "No note" : txn.getNote());
        holder.tvDate.setText(txn.getDate());
        holder.tvType.setText(txn.getType());

        String amountText = (txn.getType().equals("Income") ? "+ ₹" : "- ₹")
                + String.format(Locale.getDefault(), "%.2f", txn.getAmount());
        holder.tvAmount.setText(amountText);

        int color = txn.getType().equals("Income")
                ? android.R.color.holo_green_dark
                : android.R.color.holo_red_dark;
        holder.tvAmount.setTextColor(ContextCompat.getColor(context, color));

        // Category icon letter
        String initial = txn.getCategory().substring(0, 1).toUpperCase();
        holder.tvInitial.setText(initial);

        int bgColor = txn.getType().equals("Income")
                ? android.R.color.holo_green_light
                : android.R.color.holo_red_light;
        holder.tvInitial.setBackgroundTintList(
                ContextCompat.getColorStateList(context, bgColor));
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitial, tvCategory, tvNote, tvDate, tvAmount, tvType;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitial  = itemView.findViewById(R.id.tvInitial);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvNote     = itemView.findViewById(R.id.tvNote);
            tvDate     = itemView.findViewById(R.id.tvDate);
            tvAmount   = itemView.findViewById(R.id.tvAmount);
            tvType     = itemView.findViewById(R.id.tvType);
        }
    }
}
