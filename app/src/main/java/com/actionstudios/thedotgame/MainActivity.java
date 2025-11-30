package com.actionstudios.thedotgame;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTime;
    private AppCompatButton btnConvert, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textHourShiftResult;
    private String resultText = "";

    private final SimpleDateFormat[] inputFormats = {
            new SimpleDateFormat("h:mm a", Locale.US),
            new SimpleDateFormat("hh:mm a", Locale.US),
            new SimpleDateFormat("H:mm", Locale.US),
            new SimpleDateFormat("HH:mm", Locale.US)
    };

    private final SimpleDateFormat output24Format = new SimpleDateFormat("HH:mm", Locale.US);
    private final SimpleDateFormat output12Format = new SimpleDateFormat("h:mm a", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTime = findViewById(R.id.editTextTime);
        btnConvert = findViewById(R.id.btnConvertHourShift);
        btnCopy = findViewById(R.id.btnCopyHourShift);
        btnShare = findViewById(R.id.btnShareHourShift);
        btnReset = findViewById(R.id.btnResetHourShift);
        resultCard = findViewById(R.id.resultCardHourShift);
        textHourShiftResult = findViewById(R.id.textHourShiftResult);

        resultCard.setVisibility(View.VISIBLE);
        textHourShiftResult.setText("Converted time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertTime();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void convertTime() {
        String timeStr = editTextTime.getText().toString().trim();
        if (timeStr.isEmpty()) {
            Toast.makeText(this, "Please enter a time.", Toast.LENGTH_SHORT).show();
            return;
        }

        Date parsed = null;
        boolean is12 = false, is24 = false;
        for (SimpleDateFormat fmt : inputFormats) {
            try {
                fmt.setLenient(false);
                parsed = fmt.parse(timeStr.toUpperCase());
                if (fmt.toPattern().contains("a")) is12 = true;
                else is24 = true;
                break;
            } catch (ParseException ignored) { }
        }

        if (parsed == null) {
            textHourShiftResult.setText("Invalid time format. Use e.g. 2:30 PM or 14:30");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        String result;
        if (is12) {
            result = output24Format.format(parsed);
            resultText = "24h: " + result;
        } else {
            result = output12Format.format(parsed);
            resultText = "12h: " + result;
        }
        textHourShiftResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
        // Do not clear input!
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("HourShift Result", resultText);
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
        editTextTime.setText("");
        resultText = "";
        textHourShiftResult.setText("Converted time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}