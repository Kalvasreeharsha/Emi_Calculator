package com.example.emicalculator;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private EditText loanAmountEditText, interestRateEditText, loanTenureEditText;
    private Button calculateButton, clearHistoryButton;
    private TextView emiResultTextView;
    private ListView historyListView;
    private SharedPreferences sharedPreferences;
    private ArrayList<String> historyList;
    private ArrayAdapter<String> historyAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        loanAmountEditText = findViewById(R.id.loanAmount);
        interestRateEditText = findViewById(R.id.interestRate);
        loanTenureEditText = findViewById(R.id.loanTenure);
        calculateButton = findViewById(R.id.calculateButton);
        emiResultTextView = findViewById(R.id.emiResult);
        historyListView = findViewById(R.id.historyListView);
        clearHistoryButton = findViewById(R.id.clearHistoryButton);

        // Initialize SharedPreferences for storing history
        sharedPreferences = getSharedPreferences("EMI_Calculator", MODE_PRIVATE);


        historyList = new ArrayList<>();
        historyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historyList);
        historyListView.setAdapter(historyAdapter);

        loadHistory();

        calculateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateEMI();
            }
        });

        clearHistoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearHistory();
            }
        });

        historyListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

            }
        });
    }

    private void calculateEMI() {

        String loanAmountStr = loanAmountEditText.getText().toString();
        String interestRateStr = interestRateEditText.getText().toString();
        String loanTenureStr = loanTenureEditText.getText().toString();

        if (loanAmountStr.isEmpty() || interestRateStr.isEmpty() || loanTenureStr.isEmpty()) {
            Toast.makeText(MainActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double loanAmount = Double.parseDouble(loanAmountStr);
        double annualInterestRate = Double.parseDouble(interestRateStr);
        int loanTenureYears = Integer.parseInt(loanTenureStr);
        double monthlyInterestRate = annualInterestRate / 12 / 100;
        int loanTenureMonths = loanTenureYears * 12;

        // EMI formula: EMI = [P * r * (1 + r)^n] / [(1 + r)^n - 1]
        double emi = (loanAmount * monthlyInterestRate * Math.pow(1 + monthlyInterestRate, loanTenureMonths)) /
                (Math.pow(1 + monthlyInterestRate, loanTenureMonths) - 1);

        emiResultTextView.setText(String.format("EMI: ₹%.2f", emi));

        String historyEntry = String.format("Loan: ₹%.2f, Rate: %.2f%%, Tenure: %d years, EMI: ₹%.2f",
                loanAmount, annualInterestRate, loanTenureYears, emi);
        historyList.add(historyEntry);
        historyAdapter.notifyDataSetChanged();
        saveHistory();
    }
    private void loadHistory() {
        int historySize = sharedPreferences.getInt("history_size", 0);
        for (int i = 0; i < historySize; i++) {
            String entry = sharedPreferences.getString("history_" + i, "");
            if (!entry.isEmpty()) {
                historyList.add(entry);
            }
        }
        historyAdapter.notifyDataSetChanged();
    }
    private void saveHistory() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("history_size", historyList.size());
        for (int i = 0; i < historyList.size(); i++) {
            editor.putString("history_" + i, historyList.get(i));
        }
        editor.apply();
    }
    private void clearHistory() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        historyList.clear();
        historyAdapter.notifyDataSetChanged();
        Toast.makeText(MainActivity.this, "History cleared", Toast.LENGTH_SHORT).show();
    }
}