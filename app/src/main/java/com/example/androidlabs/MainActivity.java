package com.example.androidlabs;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView todoListView;
    EditText todoEditText;
    SwitchCompat urgentSwitch;
    Button addButton;

    ArrayList<TodoItem> items = new ArrayList<>();
    MyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        todoListView = findViewById(R.id.todoListView);
        todoEditText = findViewById(R.id.todoEditText);
        urgentSwitch = findViewById(R.id.urgentSwitch);
        addButton = findViewById(R.id.addButton);

        adapter = new MyAdapter();
        todoListView.setAdapter(adapter);

        addButton.setOnClickListener(click -> {
            String userText = todoEditText.getText().toString();
            boolean isUrgent = urgentSwitch.isChecked();

            TodoItem newItem = new TodoItem(userText, isUrgent);
            items.add(newItem);

            todoEditText.setText("");
            adapter.notifyDataSetChanged();
        });

        todoListView.setOnItemLongClickListener((parent, view, position, id) -> {

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);

            builder.setTitle(getString(R.string.delete_title));
            builder.setMessage(getString(R.string.delete_message, position));

            builder.setPositiveButton(getString(R.string.yes), (dialog, which) -> {
                items.remove(position);
                adapter.notifyDataSetChanged();
            });

            builder.setNegativeButton(getString(R.string.no), (dialog, which) -> {
                dialog.dismiss();
            });

            builder.show();
            return true;
        });
    }

    private class MyAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Object getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LayoutInflater inflater = getLayoutInflater();
            View view = inflater.inflate(R.layout.todo_item, parent, false);

            TextView todoText = view.findViewById(R.id.todoText);
            TodoItem currentItem = items.get(position);

            todoText.setText(currentItem.text);

            if (currentItem.isUrgent) {
                view.setBackgroundColor(Color.RED);
                todoText.setTextColor(Color.WHITE);
            } else {
                view.setBackgroundColor(Color.WHITE);
                todoText.setTextColor(Color.BLACK);
            }

            return view;
        }
    }
}