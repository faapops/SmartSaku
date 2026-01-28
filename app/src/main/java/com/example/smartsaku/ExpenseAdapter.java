package com.example.smartsaku;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartsaku.model.Expense;
import java.util.ArrayList;

public class ExpenseAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    Context context;
    // We use <Object> because the list now holds Strings (Headers) AND Expenses
    ArrayList<Object> list;

    public ExpenseAdapter(Context context, ArrayList<Object> list) {
        this.context = context;
        this.list = list;
    }

    // 1. Determine if the row is a Header or an Expense
    @Override
    public int getItemViewType(int position) {
        if (list.get(position) instanceof String) {
            return TYPE_HEADER;
        } else {
            return TYPE_ITEM;
        }
    }

    // 2. Select the correct XML layout based on the type
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
            return new ExpenseViewHolder(view);
        }
    }

    // 3. Bind data to the views
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == TYPE_HEADER) {
            // It's a Header (String)
            String dateTitle = (String) list.get(position);
            ((HeaderViewHolder) holder).tvHeaderDate.setText(dateTitle);
        } else {
            // It's an Expense
            Expense expense = (Expense) list.get(position);
            ExpenseViewHolder expHolder = (ExpenseViewHolder) holder;

            expHolder.tvCategory.setText(expense.getCategory());
            expHolder.tvAmount.setText(String.format("RM %.2f", expense.getAmount()));
            // We don't need to show the date inside the card anymore,
            // since the header above it shows the date!
            expHolder.tvDate.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // --- ViewHolder 1: The Date Header ---
    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvHeaderDate;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHeaderDate = itemView.findViewById(R.id.tvHeaderDate);
        }
    }

    // --- ViewHolder 2: The Expense Card ---
    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvDate, tvAmount;
        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}