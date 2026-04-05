package com.example.androidlabs;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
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

    TodoDatabaseHelper dbHelper;
    SQLiteDatabase db;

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

        dbHelper = new TodoDatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        loadDataFromDatabase();

        addButton.setOnClickListener(click -> {
            String userText = todoEditText.getText().toString().trim();
            boolean isUrgent = urgentSwitch.isChecked();

            if (userText.isEmpty()) {
                return;
            }

            ContentValues values = new ContentValues();
            values.put(TodoDatabaseHelper.COL_TASK, userText);
            values.put(TodoDatabaseHelper.COL_URGENT, isUrgent ? 1 : 0);

            long newId = db.insert(TodoDatabaseHelper.TABLE_NAME, null, values);

            TodoItem newItem = new TodoItem(newId, userText, isUrgent);
            items.add(newItem);

            todoEditText.setText("");
            urgentSwitch.setChecked(false);
            adapter.notifyDataSetChanged();
        });

        todoListView.setOnItemLongClickListener((parent, view, position, id) -> {

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);

            builder.setTitle(getString(R.string.delete_title));
            builder.setMessage(getString(R.string.delete_message, position));

            builder.setPositiveButton(getString(R.string.yes), (dialog, which) -> {
                long dbId = items.get(position).id;

                db.delete(
                        TodoDatabaseHelper.TABLE_NAME,
                        TodoDatabaseHelper.COL_ID + "=?",
                        new String[]{String.valueOf(dbId)}
                );

                items.remove(position);
                adapter.notifyDataSetChanged();
            });

            builder.setNegativeButton(getString(R.string.no), (dialog, which) -> dialog.dismiss());

            builder.show();
            return true;
        });
    }

    private void loadDataFromDatabase() {
        Cursor cursor = db.query(
                TodoDatabaseHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                null
        );

        printCursor(cursor);

        int idColIndex = cursor.getColumnIndex(TodoDatabaseHelper.COL_ID);
        int taskColIndex = cursor.getColumnIndex(TodoDatabaseHelper.COL_TASK);
        int urgentColIndex = cursor.getColumnIndex(TodoDatabaseHelper.COL_URGENT);

        while (cursor.moveToNext()) {
            long id = cursor.getLong(idColIndex);
            String task = cursor.getString(taskColIndex);
            int urgent = cursor.getInt(urgentColIndex);

            items.add(new TodoItem(id, task, urgent == 1));
        }

        cursor.close();
    }

    private void printCursor(Cursor c) {
        Log.i("DB Version", String.valueOf(db.getVersion()));
        Log.i("Columns", String.valueOf(c.getColumnCount()));

        String[] columnNames = c.getColumnNames();
        for (String name : columnNames) {
            Log.i("Column Name", name);
        }

        Log.i("Number of Rows", String.valueOf(c.getCount()));

        if (c.moveToFirst()) {
            do {
                StringBuilder row = new StringBuilder();
                for (int i = 0; i < c.getColumnCount(); i++) {
                    row.append(c.getString(i)).append(" ");
                }
                Log.i("Row", row.toString());
            } while (c.moveToNext());
        }

        c.moveToFirst();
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
            return items.get(position).id;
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