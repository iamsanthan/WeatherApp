package com.example.weathersapp;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class DailyForecastActivity extends AppCompatActivity {

    private static final String API_KEY = BuildConfig.WEATHER_API_KEY;

    private com.example.weathersapp.databinding.ActivityDailyForecastBinding binding;
    private RequestQueue requestQueue;
    private ArrayList<DayWeather> dailyList;
    private DailyWeatherAdapter dailyAdapter;
    private String currentUnit = "F";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = com.example.weathersapp.databinding.ActivityDailyForecastBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        String cityName = getIntent().getStringExtra("cityName");
        binding.forecastTitle.setText(cityName + " - 15 Day Forecast");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        Intent intent = getIntent();
        if (intent.hasExtra("unit")) {
            currentUnit = intent.getStringExtra("unit");
        }
        requestQueue = Volley.newRequestQueue(this);
        setupRecyclerView();
        loadDailyForecast();
    }

    private void setupRecyclerView() {
        dailyList = new ArrayList<>();
        dailyAdapter = new DailyWeatherAdapter(dailyList, currentUnit);
        binding.dailyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.dailyRecyclerView.setAdapter(dailyAdapter);
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    private void loadDailyForecast() {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, R.string.error_no_network, Toast.LENGTH_LONG).show();
            return;
        }
        String location = getSharedPreferences("WeatherPrefs", MODE_PRIVATE).getString("location", "Chicago,IL");
        String encodedLocation = Uri.encode(location);
        String url = "https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline/" + encodedLocation + "?key=" + API_KEY + "&unitGroup=us";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, response -> parseDailyData(response), error -> {Toast.makeText(this, R.string.error_loading_data, Toast.LENGTH_LONG).show();error.printStackTrace();});
        requestQueue.add(request);
    }

    private void parseDailyData(JSONObject response) {
        try {
            JSONArray daysArray = response.getJSONArray("days");
            dailyList.clear();
            for (int i = 0; i < Math.min(15, daysArray.length()); i++) {
                JSONObject dayObj = daysArray.getJSONObject(i);
                DayWeather day = new DayWeather(
                    dayObj.getString("datetime"),
                    dayObj.getLong("datetimeEpoch"),
                    dayObj.getDouble("tempmax"),
                    dayObj.getDouble("tempmin"),
                    dayObj.getDouble("temp"),
                    dayObj.getString("description"),
                    dayObj.getString("icon"),
                    dayObj.getDouble("precipprob"),
                    dayObj.getInt("uvindex")
                );
                JSONArray hoursArray = dayObj.getJSONArray("hours");
                for (int j = 0; j < hoursArray.length(); j++) {
                    JSONObject hourObj = hoursArray.getJSONObject(j);
                    String hourTime = hourObj.getString("datetime");
                    if (hourTime.equals("08:00:00")) {
                        day.setMorningTemp(hourObj.getDouble("temp"));
                    } else if (hourTime.equals("13:00:00")) {
                        day.setAfternoonTemp(hourObj.getDouble("temp"));
                    } else if (hourTime.equals("17:00:00")) {
                        day.setEveningTemp(hourObj.getDouble("temp"));
                    } else if (hourTime.equals("23:00:00")) {
                        day.setNightTemp(hourObj.getDouble("temp"));
                    }
                }
                if (currentUnit.equals("C")) {
                    day.setTempmax(WeatherUtils.convertTemp(day.getTempmax(), true));
                    day.setTempmin(WeatherUtils.convertTemp(day.getTempmin(), true));
                    day.setTemp(WeatherUtils.convertTemp(day.getTemp(), true));
                    day.setMorningTemp(WeatherUtils.convertTemp(day.getMorningTemp(), true));
                    day.setAfternoonTemp(WeatherUtils.convertTemp(day.getAfternoonTemp(), true));
                    day.setEveningTemp(WeatherUtils.convertTemp(day.getEveningTemp(), true));
                    day.setNightTemp(WeatherUtils.convertTemp(day.getNightTemp(), true));
                }
                dailyList.add(day);
            }
            dailyAdapter.notifyDataSetChanged();
        } catch (JSONException e) {
            Toast.makeText(this, "Error parsing weather data", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
    }
}
