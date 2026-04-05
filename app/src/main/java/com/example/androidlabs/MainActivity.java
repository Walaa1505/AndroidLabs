package com.example.androidlabs;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    ImageView catImageView;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        catImageView = findViewById(R.id.catImageView);
        progressBar = findViewById(R.id.progressBar);
        progressBar.setMax(100);

        new CatImages().execute();
    }

    private class CatImages extends AsyncTask<String, Integer, String> {

        Bitmap catBitmap;
        boolean newImageReady = false;

        @Override
        protected String doInBackground(String... strings) {

            while (true) {
                try {
                    URL jsonUrl = new URL("https://cataas.com/cat?json=true");
                    HttpURLConnection jsonConnection = (HttpURLConnection) jsonUrl.openConnection();
                    jsonConnection.connect();

                    InputStream jsonInputStream = jsonConnection.getInputStream();
                    ByteArrayOutputStream jsonOutput = new ByteArrayOutputStream();

                    int data;
                    while ((data = jsonInputStream.read()) != -1) {
                        jsonOutput.write(data);
                    }

                    String jsonText = jsonOutput.toString();
                    JSONObject jsonObject = new JSONObject(jsonText);

                    String id = jsonObject.getString("id");
                    String imageUrl = jsonObject.getString("url");

                    if (!imageUrl.startsWith("http")) {
                        imageUrl = "https://cataas.com" + imageUrl;
                    }

                    File imageFile = new File(getFilesDir(), id + ".png");

                    if (imageFile.exists()) {
                        catBitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
                    } else {
                        URL catUrl = new URL(imageUrl);
                        HttpURLConnection imageConnection = (HttpURLConnection) catUrl.openConnection();
                        imageConnection.connect();

                        InputStream imageInputStream = imageConnection.getInputStream();
                        catBitmap = BitmapFactory.decodeStream(imageInputStream);

                        FileOutputStream fos = new FileOutputStream(imageFile);
                        catBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                        fos.flush();
                        fos.close();

                        imageInputStream.close();
                        imageConnection.disconnect();
                    }

                    jsonInputStream.close();
                    jsonConnection.disconnect();

                    newImageReady = true;
                    publishProgress(0);

                    for (int i = 0; i <= 100; i++) {
                        publishProgress(i);
                        Thread.sleep(30);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            progressBar.setProgress(values[0]);

            if (newImageReady) {
                catImageView.setImageBitmap(catBitmap);
                newImageReady = false;
            }
        }
    }
}