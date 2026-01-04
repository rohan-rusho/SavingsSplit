package com.manipathak1105.UCMONEY;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextSavings, editTextCategories;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textSavingsSplitResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSavings = findViewById(R.id.editTextSavings);
        editTextCategories = findViewById(R.id.editTextCategories);
        btnCalculate = findViewById(R.id.btnCalculateSavingsSplit);
        btnCopy = findViewById(R.id.btnCopySavingsSplit);
        btnShare = findViewById(R.id.btnShareSavingsSplit);
        btnReset = findViewById(R.id.btnResetSavingsSplit);
        resultCard = findViewById(R.id.resultCardSavingsSplit);
        textSavingsSplitResult = findViewById(R.id.textSavingsSplitResult);

        resultCard.setVisibility(View.VISIBLE);
        textSavingsSplitResult.setText("Per-category split will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateSavingsSplit();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateSavingsSplit() {
        String savingsStr = editTextSavings.getText().toString().trim();
        String categoriesStr = editTextCategories.getText().toString().trim();

        if (savingsStr.isEmpty() || categoriesStr.isEmpty()) {
            Toast.makeText(this, "Enter both savings and categories.", Toast.LENGTH_SHORT).show();
            return;
        }

        double savings;
        int categories;
        try {
            savings = Double.parseDouble(savingsStr.replaceAll("[^0-9.\\-]", ""));
            categories = Integer.parseInt(categoriesStr.replaceAll("[^0-9]", ""));
            if (categories <= 0) throw new Exception();
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numbers (categories must be > 0).", Toast.LENGTH_SHORT).show();
            return;
        }

        double perCategory = savings / categories;

        DecimalFormat df = new DecimalFormat("#.######");
        resultText = "Each category gets: " + df.format(perCategory);

        textSavingsSplitResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SavingsSplit Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextSavings.setText("");
        editTextCategories.setText("");
        resultText = "";
        textSavingsSplitResult.setText("Per-category split will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}