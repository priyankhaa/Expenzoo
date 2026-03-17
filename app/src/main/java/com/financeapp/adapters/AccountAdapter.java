package com.financeapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.financeapp.R;
import com.financeapp.models.Account;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AccountAdapter extends RecyclerView.Adapter<AccountAdapter.ViewHolder> {

    private final Context context;
    private List<Account> accounts = new ArrayList<>();
    private final AccountClickListener listener;

    public interface AccountClickListener {
        void onEditClick(Account account);
        void onDeleteClick(Account account);
    }

    public AccountAdapter(Context context, AccountClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_account, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Account account = accounts.get(position);

        holder.tvAccountName.setText(account.getName());
        holder.tvAccountType.setText(account.getType());
        holder.tvBalance.setText(String.format(Locale.getDefault(), "₹ %.2f", account.getBalance()));

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(account));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(account));
    }

    @Override
    public int getItemCount() { return accounts.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAccountName, tvAccountType, tvBalance;
        ImageButton btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAccountName = itemView.findViewById(R.id.tvAccountName);
            tvAccountType = itemView.findViewById(R.id.tvAccountType);
            tvBalance     = itemView.findViewById(R.id.tvBalance);
            btnEdit       = itemView.findViewById(R.id.btnEdit);
            btnDelete     = itemView.findViewById(R.id.btnDelete);
        }
    }
}
