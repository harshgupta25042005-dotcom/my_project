package com.example.my_project;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private EditText cityNameInput;
    private TextView cityNameText, temperatureText, humidityText, descriptionText;
    private ImageView weatherIcon;
    private Button refreshButton;

    private static final String API_KEY ="352f8c908d14e4e2d82fa0f706bea180";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cityNameInput = findViewById(R.id.citynameinput);
        cityNameText = findViewById(R.id.citynameinput);
        temperatureText = findViewById(R.id.tempraturetext);
        humidityText = findViewById(R.id.humiditytext);
        descriptionText = findViewById(R.id.descriptiontext);
        weatherIcon = findViewById(R.id.WeatherIcon);
        refreshButton = findViewById(R.id.fetchweatherbutton);

        refreshButton.setOnClickListener(view -> {
            String city = cityNameInput.getText().toString().trim();
            if (!city.isEmpty()) {
                fetchWeatherData(city);
            } else {
                cityNameInput.setError("Please enter a city name");
            }
        });

        fetchWeatherData("Mumbai"); // Default city
    }

    private void fetchWeatherData(String cityName) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + cityName + "&appid=" + API_KEY + "&units=metric";

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).build();

            try {
                Response response = client.newCall(request).execute();
                if (response.isSuccessful()) {
                    String result = response.body().string();
                    runOnUiThread(() -> updateUI(result));
                } else {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this,
                            "City not found or API error", Toast.LENGTH_SHORT).show());
                }
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "Network error", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void updateUI(String result) {
        try {
            JSONObject jsonObject = new JSONObject(result);
            JSONObject location = jsonObject.getJSONObject("location");
            JSONObject current = jsonObject.getJSONObject("current");

            String city = location.getString("name");
            double temperature = current.getDouble("temperature");
            int humidity = current.getInt("humidity");
            JSONArray descriptions = current.getJSONArray("weather_descriptions");
            String description = descriptions.getString(0);

            cityNameText.setText("City: " + city);
            temperatureText.setText("Temperature: " + temperature + "°C");
            humidityText.setText("Humidity: " + humidity + "%");
            descriptionText.setText("Condition: " + description);



        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing weather data", Toast.LENGTH_SHORT).show();
        }
    }
}
