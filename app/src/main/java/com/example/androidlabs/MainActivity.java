package com.example.androidlabs;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    TextView titleText;
    Button pressButton;
    Switch switch1;
    CheckBox checkBox;
    EditText editText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_linear);

        titleText = findViewById(R.id.titleText);
        pressButton = findViewById(R.id.pressButton);
        switch1 = findViewById(R.id.switch1);
        checkBox = findViewById(R.id.checkBox);
        editText = findViewById(R.id.editText);

        pressButton.setOnClickListener(v -> {
            String userText = editText.getText().toString();

            if (!userText.isEmpty()) {
                titleText.setText(userText);
            } else {
                titleText.setText(getString(R.string.title_text));
            }

            Toast.makeText(
                    MainActivity.this,
                    getString(R.string.toast_message),
                    Toast.LENGTH_SHORT
            ).show();
        });

        checkBox.setOnClickListener(v -> {
            Snackbar.make(v, getString(R.string.snackbar_message), Snackbar.LENGTH_LONG)
                    .setAction(getString(R.string.undo_text), view -> checkBox.setChecked(false))
                    .show();
        });
    }
}