package com.example.weatherapp;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    private EditText city;
    private Button btn;
    private TextView txtCity, txtTemp, txtcondition, txtHumidity, txtpressure, txtWind;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;
    private final String API_KEY = "60bf2b91b4178b326b0bbc698456d9a4";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle window insets for Edge-to-Edge support
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        city = findViewById(R.id.city);
        btn = findViewById(R.id.btn);
        txtCity = findViewById(R.id.txtCity);
        txtTemp = findViewById(R.id.txtTemp);
        txtcondition = findViewById(R.id.txtcondition);
        txtHumidity = findViewById(R.id.txtHumidity);
        txtpressure = findViewById(R.id.txtpressure);
        txtWind = findViewById(R.id.txtWind);
        progressBar = findViewById(R.id.progressBar);

        // Initialize Volley RequestQueue
        requestQueue = Volley.newRequestQueue(this);

        btn.setOnClickListener(v -> {
            String cityName = city.getText().toString().trim();
            if (!cityName.isEmpty()) {
                getWeather(cityName);
            } else {
                Toast.makeText(MainActivity.this, "Please enter a city name", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getWeather(String cityName) {
        // Show loading indicator
        progressBar.setVisibility(View.VISIBLE);
        
        // Encode city name for URL safety
        String encodedCity = android.net.Uri.encode(cityName);
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + encodedCity + "&appid=" + API_KEY + "&units=metric";

        @SuppressLint("SetTextI18n") JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        String name = response.getString("name");
                        JSONObject main = response.getJSONObject("main");
                        double temp = main.getDouble("temp");
                        int humidity = main.getInt("humidity");
                        int pressure = main.getInt("pressure");

                        JSONObject wind = response.getJSONObject("wind");
                        double speed = wind.getDouble("speed");

                        String condition = response.getJSONArray("weather").getJSONObject(0).getString("description");

                        // Display fetched data
                        txtCity.setText("City: " + name);
                        txtTemp.setText("Temperature: " + temp + "°C");
                        txtcondition.setText("Condition: " + condition);
                        txtHumidity.setText("Humidity: " + humidity + "%");
                        txtpressure.setText("Pressure: " + pressure + " hPa");
                        txtWind.setText("Wind Speed: " + speed + " m/s");

                    } catch (JSONException e) {
                        Log.e("WeatherApp", "JSON Parsing error", e);
                        Toast.makeText(MainActivity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    String message = "Error fetching data";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String errorStr = new String(error.networkResponse.data);
                            JSONObject errorObj = new JSONObject(errorStr);
                            message = errorObj.getString("message");
                        } catch (Exception e) {
                            message = error.getMessage();
                        }
                    }
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(jsonObjectRequest);
    }
}
