package com.example.smartsaku;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartsaku.database.DatabaseHelper;
import com.example.smartsaku.model.Expense;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    TextView tvTotalSpent, tvDailyBudget;
    FloatingActionButton fabAdd;
    androidx.cardview.widget.CardView cvBudgetCard;

    RecyclerView recyclerView;
    ExpenseAdapter adapter;
    ArrayList<Object> expenseList;

    SharedPreferences sharedPreferences;

    // --- UPDATED: Variable to hold the logged-in user ---
    String currentUsername;
    private static final String SHARED_PREF_NAME = "BudgetApp";

    // Note: KEY_BUDGET is removed because we now generate keys dynamically based on username

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Add this line
        cvBudgetCard = findViewById(R.id.cardView);

        // --- NEW: Set Custom Title for Dashboard ---
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("SmartSaku");
        }

        dbHelper = new DatabaseHelper(this);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvDailyBudget = findViewById(R.id.tvDailyBudget);
        fabAdd = findViewById(R.id.fabAdd);

        // 1. GET THE CURRENT USER (Must happen before loading data)
        sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, MODE_PRIVATE);
        currentUsername = sharedPreferences.getString("current_user", "Guest");

        recyclerView = findViewById(R.id.recyclerViewExpenses);
        expenseList = new ArrayList<>();
        adapter = new ExpenseAdapter(this, expenseList);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 2. Load Data for THIS user only
        updateDashboard();
        loadExpenses();
        createNotificationChannel();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        fabAdd.setOnClickListener(v -> showAddExpenseDialog());
        tvDailyBudget.setOnClickListener(v -> showSetBudgetDialog());
    }

    // --- UPDATED: Pass currentUsername to getAllExpenses ---
    private void loadExpenses() {
        expenseList.clear();
        Cursor cursor = dbHelper.getAllExpenses(currentUsername); // <--- User specific
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String id = cursor.getString(0);
                double amount = cursor.getDouble(1);
                String category = cursor.getString(2);
                String note = cursor.getString(3);
                String date = cursor.getString(4);
                // The 5th column (index 5) is username, we don't need to show it in the list

                expenseList.add(new Expense(id, amount, category, date));
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }

    // --- UPDATED: Save Limit using Unique Key (limit_username) ---
    private void showSetBudgetDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set Daily Limit");
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Enter amount");
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newLimitStr = input.getText().toString();
            if (!newLimitStr.isEmpty()) {
                float newLimit = Float.parseFloat(newLimitStr);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                // SAVE WITH UNIQUE KEY
                editor.putFloat("limit_" + currentUsername, newLimit);
                editor.apply();
                updateDashboard();
                Toast.makeText(MainActivity.this, "Budget Updated!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // --- UPDATED: Get Limit using Unique Key ---
    private float getDailyLimit() {
        return sharedPreferences.getFloat("limit_" + currentUsername, 20.00f);
    }

    // --- UPDATED: Pass currentUsername when adding expense ---
    private void showAddExpenseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_expense, null);
        builder.setView(view);
        final AlertDialog dialog = builder.create();
        dialog.show();

        final EditText etAmount = view.findViewById(R.id.etAmount);
        final EditText etNote = view.findViewById(R.id.etNote);
        final Spinner spinnerCategory = view.findViewById(R.id.spinnerCategory);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        String[] categories = {"Food", "Transport", "Entertainment", "Stationery", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        btnSave.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString();
            String category = spinnerCategory.getSelectedItem().toString();
            String note = etNote.getText().toString();

            if (!amountStr.isEmpty()) {
                double amount = Double.parseDouble(amountStr);

                // PASS USERNAME HERE
                boolean success = dbHelper.addExpense(amount, category, note, currentUsername);

                if (success) {
                    Toast.makeText(MainActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
                    updateDashboard();
                    loadExpenses();
                    checkBudgetAndNotify();
                    dialog.dismiss();
                } else {
                    Toast.makeText(MainActivity.this, "Error saving", Toast.LENGTH_SHORT).show();
                }
            } else {
                etAmount.setError("Required");
            }
        });
        btnCancel.setOnClickListener(v -> dialog.dismiss());
    }

    // --- UPDATED: Pass currentUsername to get total ---
    private void updateDashboard() {
        double totalSpent = dbHelper.getTodayTotal(currentUsername);
        float currentLimit = getDailyLimit();

        tvTotalSpent.setText(String.format("RM %.2f", totalSpent));
        tvDailyBudget.setText(String.format("RM %.2f", currentLimit));

        // --- NEW: Color Changing Logic ---
        if (totalSpent > currentLimit) {
            // Over Limit? Turn RED
            cvBudgetCard.setCardBackgroundColor(getResources().getColor(R.color.money_alert));
        } else {
            // Safe? Turn GREEN
            cvBudgetCard.setCardBackgroundColor(getResources().getColor(R.color.money_primary));
        }
    }

    // --- UPDATED: Pass currentUsername to get total ---
    private void checkBudgetAndNotify() {
        double totalSpent = dbHelper.getTodayTotal(currentUsername); // <--- User specific
        float currentLimit = getDailyLimit();
        if (totalSpent > currentLimit) {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "budget_channel")
                    .setSmallIcon(android.R.drawable.stat_notify_error)
                    .setContentTitle("Budget Alert!")
                    .setContentText("You have exceeded your daily limit of RM " + currentLimit)
                    .setPriority(NotificationCompat.PRIORITY_HIGH);
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            manager.notify(1, builder.build());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "BudgetAlerts";
            String description = "Notifications for budget limit";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("budget_channel", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            android.content.Intent intent = new android.content.Intent(this, ProfileActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}