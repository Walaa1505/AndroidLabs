package com.example.androidlabs;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<Character> characters = new ArrayList<>();
    MyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.starWarsListView);
        adapter = new MyAdapter();
        listView.setAdapter(adapter);

        new StarWarsAPI().execute();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Character selected = characters.get(position);

            Bundle data = new Bundle();
            data.putString("name", selected.name);
            data.putString("height", selected.height);
            data.putString("mass", selected.mass);

            View fragmentContainer = findViewById(R.id.detailsFragmentContainer);

            if (fragmentContainer == null) {
                Intent intent = new Intent(MainActivity.this, EmptyActivity.class);
                intent.putExtras(data);
                startActivity(intent);
            } else {
                DetailsFragment fragment = new DetailsFragment();
                fragment.setArguments(data);

                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.detailsFragmentContainer, fragment);
                transaction.commit();
            }
        });
    }

    private class StarWarsAPI extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... strings) {
            try {
                URL url = new URL("https://swapi.dev/api/people/?format=json");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                InputStream inputStream = connection.getInputStream();
                ByteArrayOutputStream output = new ByteArrayOutputStream();

                int data;
                while ((data = inputStream.read()) != -1) {
                    output.write(data);
                }

                inputStream.close();
                connection.disconnect();

                return output.toString();

            } catch (Exception e) {
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                if (result == null) return;

                JSONObject jsonObject = new JSONObject(result);
                JSONArray results = jsonObject.getJSONArray("results");

                characters.clear();

                for (int i = 0; i < results.length(); i++) {
                    JSONObject obj = results.getJSONObject(i);

                    String name = obj.getString("name");
                    String height = obj.getString("height");
                    String mass = obj.getString("mass");

                    characters.add(new Character(name, height, mass));
                }

                adapter.notifyDataSetChanged();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private class MyAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return characters.size();
        }

        @Override
        public Object getItem(int position) {
            return characters.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LayoutInflater inflater = getLayoutInflater();
            View view = inflater.inflate(android.R.layout.simple_list_item_1, parent, false);

            TextView text = view.findViewById(android.R.id.text1);
            text.setText(characters.get(position).name);

            return view;
        }
    }
}