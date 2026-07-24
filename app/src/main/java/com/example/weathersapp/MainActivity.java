package com.example.weathersapp;

import com.example.weathersapp.BuildConfig;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;

import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.gson.Gson;
import android.location.Geocoder;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = BuildConfig.WEATHER_API_KEY;
    private static final int LOCATION_PERMISSION_REQUEST = 100;

    private com.example.weathersapp.databinding.ActivityMainBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private RequestQueue requestQueue;

    private WeatherData weatherData;
    private ArrayList<HourlyWeather> hourlyList;
    private HourlyWeatherAdapter hourlyAdapter;

    private double currentLatitude;
    private double currentLongitude;
    private String currentLocation;
    private boolean isActualLocation = true;
    private String currentUnit = "F";
    private static String timezone;
    private long currentDateTimeEpoch;
    private boolean restoredFromRotation = false;


    public static String getTimezone() {
        return timezone;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (weatherData != null) {
            outState.putString("savedWeatherJson", new Gson().toJson(weatherData));
            outState.putString("savedUnit", currentUnit);
            outState.putString("savedLocation", currentLocation);
            outState.putLong("savedEpoch", currentDateTimeEpoch);
            outState.putString("savedTimezone", timezone);
        }
    }


    private void restoreSavedData(Bundle savedInstanceState) {
        String json = savedInstanceState.getString("savedWeatherJson");
        if (json != null) {
            weatherData = new Gson().fromJson(json, WeatherData.class);
            currentUnit = savedInstanceState.getString("savedUnit", "F");
            currentLocation = savedInstanceState.getString("savedLocation", currentLocation);
            currentDateTimeEpoch = savedInstanceState.getLong("savedEpoch", 0);
            timezone = savedInstanceState.getString("savedTimezone", TimeZone.getDefault().getID());
            String resolvedAddress = weatherData.getResolvedAddress();
            String city = resolvedAddress.split(",")[0].trim();
            updateCityDateTime(city);
            updateUI();
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = com.example.weathersapp.databinding.ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.temperatureChart.setVisibility(View.GONE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requestQueue = Volley.newRequestQueue(this);
        setupRecyclerView();
        setupIconBar();
        updateUnitIcon();
        if (savedInstanceState != null) {
            restoredFromRotation = true;
            restoreSavedData(savedInstanceState);
        }
        if (!restoredFromRotation) {
            requestLocationAndLoadWeather();
        }
        binding.swipeRefresh.setOnRefreshListener(() -> {
            loadWeatherData();
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    private void setupRecyclerView() {
        hourlyList = new ArrayList<>();
        hourlyAdapter = new HourlyWeatherAdapter(hourlyList, currentUnit);
        binding.hourlyRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.hourlyRecyclerView.setAdapter(hourlyAdapter);
    }

    private void setupIconBar() {
        binding.iconLocation.setOnClickListener(v -> showLocationDialog());
        binding.iconForecast.setOnClickListener(v -> openDailyForecast());
        binding.iconUnit.setOnClickListener(v -> toggleUnit());
        binding.iconShare.setOnClickListener(v -> shareWeather());
        binding.iconReset.setOnClickListener(v -> resetToActualLocation());
        binding.iconMap.setOnClickListener(v -> showOnMap());
    }

    private void updateUnitIcon() {
        int resId = currentUnit.equals("C") ? R.drawable.units_f : R.drawable.units_c;
        binding.iconUnit.setImageResource(resId);
    }

    private void requestLocationAndLoadWeather() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION_REQUEST);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                    if (location != null) {
                        currentLatitude = location.getLatitude();
                        currentLongitude = location.getLongitude();
                        currentLocation = currentLatitude + "," + currentLongitude;
                        isActualLocation = true;
                        loadWeatherData();
                    } else {
                        currentLocation = "Chicago,IL";
                        isActualLocation = false;
                        loadWeatherData();
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
                    currentLocation = "Chicago,IL";
                    isActualLocation = false;
                    loadWeatherData();
                });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                requestLocationAndLoadWeather();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                currentLocation = "Chicago,IL";
                isActualLocation = false;
                loadWeatherData();
            }
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    private void loadWeatherData() {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, R.string.error_no_network, Toast.LENGTH_LONG).show();
            return;
        }
        getSharedPreferences("WeatherPrefs", MODE_PRIVATE).edit().putString("location", currentLocation).apply();
        String encodedLocation = Uri.encode(currentLocation);
        String url = "https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline/" + encodedLocation + "?key=" + API_KEY + "&unitGroup=us";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, response -> parseWeatherData(response), error -> {Toast.makeText(this, R.string.error_loading_data, Toast.LENGTH_LONG).show();error.printStackTrace();});
        requestQueue.add(request);
    }

    private void parseWeatherData(JSONObject response) {
        try {
            double latitude = response.getDouble("latitude");
            double longitude = response.getDouble("longitude");
            String resolvedAddress = response.getString("resolvedAddress");
            timezone = response.optString("timezone", TimeZone.getDefault().getID());
            weatherData = new WeatherData(latitude, longitude, resolvedAddress);
            JSONObject current = response.getJSONObject("currentConditions");
            currentDateTimeEpoch = current.getLong("datetimeEpoch");
            if (resolvedAddress.matches("^[-+]?\\d+\\.\\d+,\\s*[-+]?\\d+\\.\\d+$")) {
                geocodeLocation(latitude, longitude);
            } else {
                String[] parts = resolvedAddress.split(",");
                updateCityDateTime(parts[0].trim());
            }
            current = response.getJSONObject("currentConditions");
            double temp = current.optDouble("temp", 0.0);
            double feelslike = current.optDouble("feelslike", 0.0);
            double humidity = current.optDouble("humidity", 0.0);
            int uvindex = current.optInt("uvindex", 0);
            double windspeed = current.optDouble("windspeed", 0.0);
            double winddir = current.optDouble("winddir", 0.0);
            Double windgust = current.has("windgust") && !current.isNull("windgust") ? current.optDouble("windgust", 0.0) : null;
            double visibility = current.optDouble("visibility", 0.0);
            double cloudcover = current.optDouble("cloudcover", 0.0);
            String conditions = current.optString("conditions", "N/A");
            String icon = current.optString("icon", "unknown");
            long sunriseEpoch = current.optLong("sunriseEpoch", 0);
            long sunsetEpoch = current.optLong("sunsetEpoch", 0);
            CurrentConditions currentConditions = new CurrentConditions(
                    temp,
                    feelslike,
                    humidity,
                    uvindex,
                    windspeed,
                    winddir,
                    windgust,
                    visibility,
                    cloudcover,
                    conditions,
                    icon,
                    sunriseEpoch,
                    sunsetEpoch
            );
            weatherData.setCurrentConditions(currentConditions);
            JSONArray daysArray = response.getJSONArray("days");
            ArrayList<DayWeather> daysList = new ArrayList<>();
            hourlyList.clear();
            long currentTime = currentDateTimeEpoch / 1000;
            int hourlyCount = 0;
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
                ArrayList<HourlyWeather> dayHours = new ArrayList<>();
                for (int j = 0; j < hoursArray.length(); j++) {
                    JSONObject hourObj = hoursArray.getJSONObject(j);
                    long hourEpoch = hourObj.getLong("datetimeEpoch");
                    HourlyWeather hour = new HourlyWeather(
                        hourObj.getString("datetime"),
                        hourEpoch,
                        hourObj.getDouble("temp"),
                        hourObj.getString("conditions"),
                        hourObj.getString("icon")
                    );
                    dayHours.add(hour);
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
                    if (i < 3 && hourEpoch >= currentTime && hourlyCount < 24) {
                        hourlyList.add(hour);
                        hourlyCount++;
                    }
                }
                day.setHours(dayHours);
                daysList.add(day);
            }

            weatherData.setDays(daysList);
            updateUI();
        } catch (JSONException e) {
            Toast.makeText(this, "Error parsing weather data", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void updateCityDateTime(String cityName) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM d h:mm a", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone(timezone));
            Date date = new Date(currentDateTimeEpoch * 1000);
            String formattedDateTime = sdf.format(date);
            String headerText = String.format(Locale.getDefault(), "%s, %s", cityName, formattedDateTime);
            binding.cityDateTime.setText(headerText);
        } catch (Exception e) {
            binding.cityDateTime.setText(cityName);
            e.printStackTrace();
        }
    }

    private void geocodeLocation(double lat, double lon) {
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    String cityName = addresses.get(0).getLocality();
                    if (cityName != null) {
                        runOnUiThread(() -> updateCityDateTime(cityName));
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void updateUI() {
        if (weatherData == null) return;
        CurrentConditions current = weatherData.getCurrentConditions();
        double displayTemp = currentUnit.equals("C") ? WeatherUtils.convertTemp(current.getTemp(), true) : current.getTemp();
        binding.currentTemp.setText(String.format("%.0f°", displayTemp) + currentUnit);
        double displayFeels = currentUnit.equals("C") ? WeatherUtils.convertTemp(current.getFeelslike(), true) : current.getFeelslike();
        binding.feelsLike.setText(String.format("%.0f°", displayFeels) + currentUnit);
        binding.humidity.setText(String.format("%.0f%%", current.getHumidity()));
        binding.uvIndex.setText(String.valueOf(current.getUvindex()));
        String windDir = WeatherUtils.getDirection(current.getWinddir());
        String windText = windDir + " " + String.format("%.0f mph", current.getWindspeed());
        if (current.getWindgust() != null) {
            windText += String.format(" (Gust: %.0f mph)", current.getWindgust());
        }
        binding.wind.setText(windText);
        binding.visibility.setText(String.format("%.0f mi", current.getVisibility()));
        binding.weatherDescription.setText(current.getConditions() + " (Cloud cover: " + String.format("%.0f%%)", current.getCloudcover()));
        int iconId = WeatherUtils.getIconResourceId(current.getIcon());
        binding.weatherIcon.setImageResource(iconId);
        if(binding.sunriseSunset != null) {
            binding.sunriseSunset.setText(WeatherUtils.formatTime(current.getSunriseEpoch()) + " / " + WeatherUtils.formatTime(current.getSunsetEpoch()));
        }
        else {
            binding.sunrise.setText(WeatherUtils.formatTime(current.getSunriseEpoch()));
            binding.sunset.setText(WeatherUtils.formatTime(current.getSunsetEpoch()));
        }
        ColorMaker.setColorGradient(binding.mainLayout, displayTemp, currentUnit);
        updateHourlyForecast();
        updateTemperatureChart();
    }

    private void updateHourlyForecast() {
        if (weatherData == null || weatherData.getDays().isEmpty()) return;
        hourlyList.clear();
        long currentTime = currentDateTimeEpoch;
        int hourlyCount = 0;
        ArrayList<HourlyWeather> firstDayHours = weatherData.getDays().get(0).getHours();
        if(hourlyList.size()>0) {
        }
        for (int i = 0; i < Math.min(3, weatherData.getDays().size()) && hourlyCount < 24; i++) {
            ArrayList<HourlyWeather> dayHours = weatherData.getDays().get(i).getHours();
            for (HourlyWeather hour : dayHours) {
                if (hour.getDatetimeEpoch() > currentTime && hourlyCount < 24) {
                    double temp = currentUnit.equals("C") ? WeatherUtils.convertTemp(hour.getTemp(), true) : hour.getTemp();
                    HourlyWeather displayHour = new HourlyWeather(
                        hour.getDatetime(),
                        hour.getDatetimeEpoch(),
                        temp,
                        hour.getConditions(),
                        hour.getIcon()
                    );
                    hourlyList.add(displayHour);
                    hourlyCount++;
                }
            }
        }
        hourlyAdapter.updateUnit(currentUnit);
    }

    private class HourAxisValueFormatter extends ValueFormatter {
        @Override
        public String getAxisLabel(float value, AxisBase axis) {
            int hour = (int) value;
            if (hour < 0 || hour > 24) return "";
            if (hour == 0 || hour == 24) {
                return "12am";
            } else if (hour < 12) {
                return hour + "am";
            } else if (hour == 12) {
                return "12pm";
            } else {
                return (hour - 12) + "pm";
            }
        }
    }

    private void updateTemperatureChart() {
        if (weatherData == null || weatherData.getDays().isEmpty()) return;
        binding.temperatureChart.setVisibility(View.VISIBLE);
        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<HourlyWeather> firstDayHours = weatherData.getDays().get(0).getHours();
        for (int i = 0; i < Math.min(24, firstDayHours.size()); i++) {
            HourlyWeather hour = firstDayHours.get(i);
            float temp = (float) (currentUnit.equals("C") ? WeatherUtils.convertTemp(hour.getTemp(), true) : hour.getTemp());
            entries.add(new Entry(i, temp));
        }
        HourlyWeather twentyFifthHour = weatherData.getDays().get(1).getHours().get(0);
        float twentyFifthTemp = (float) (currentUnit.equals("C") ? WeatherUtils.convertTemp(twentyFifthHour.getTemp(), true) : twentyFifthHour.getTemp());
        entries.add(new Entry(25, twentyFifthTemp));
        long firstHourEpoch = firstDayHours.get(0).getDatetimeEpoch();
        long currentEpoch = currentDateTimeEpoch;
        int currentIndex = (int) ((currentEpoch - firstHourEpoch) / 3600);
        if (currentIndex < 0) currentIndex = 0;
        if (currentIndex > 25) currentIndex = 25;
        XAxis xAxis = binding.temperatureChart.getXAxis();
        xAxis.removeAllLimitLines();
        xAxis.setValueFormatter(new HourAxisValueFormatter());
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, false);
        LimitLine currentTimeLine = new LimitLine(currentIndex, "NOW");
        currentTimeLine.setLineColor(Color.RED);
        currentTimeLine.setLineWidth(2f);
        currentTimeLine.setTextColor(Color.WHITE);
        currentTimeLine.setTextSize(10f);
        xAxis.addLimitLine(currentTimeLine);
        xAxis.setDrawLimitLinesBehindData(true);
        LineDataSet dataSet = new LineDataSet(entries, "° Temperature");
        dataSet.setColor(Color.WHITE);
        dataSet.setCircleColor(Color.WHITE);
        dataSet.setCircleRadius(3f);
        dataSet.setLineWidth(2f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.WHITE);
        dataSet.setFillAlpha(50);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);
        LineData lineData = new LineData(dataSet);
        binding.temperatureChart.setData(lineData);
        binding.temperatureChart.getDescription().setEnabled(false);
        binding.temperatureChart.getLegend().setTextColor(Color.WHITE);
        binding.temperatureChart.getXAxis().setTextColor(Color.WHITE);
        binding.temperatureChart.getAxisLeft().setTextColor(Color.WHITE);
        binding.temperatureChart.getAxisRight().setEnabled(false);
        binding.temperatureChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        binding.temperatureChart.animateY(1000);
        binding.temperatureChart.invalidate();
    }

    private void showLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.enter_location);
        builder.setMessage("For US locations, enter as 'City', or 'City,State'\n\nFor international locations enter as 'City, Country'");
        View dialogView = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_1, null);
        EditText input = new EditText(this);
        builder.setView(input);
        builder.setPositiveButton(R.string.ok, (dialog, which) -> {
            String location = input.getText().toString().trim();
            if (!location.isEmpty()) {
                currentLocation = location;
                isActualLocation = false;
                loadWeatherData();
            }
        });
        builder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void openDailyForecast() {
        if (weatherData != null && !weatherData.getDays().isEmpty()) {
            String cityDateTime = binding.cityDateTime.getText().toString();
            String cityName = cityDateTime.split(",")[0].trim();
            Intent intent = new Intent(this, DailyForecastActivity.class);
            intent.putExtra("cityName", cityName);
            intent.putExtra("unit", currentUnit);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Please wait for weather data to load", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleUnit() {
        if (currentUnit.equals("F")) {
            currentUnit = "C";
        } else {
            currentUnit = "F";
        }
        updateUI();
        updateUnitIcon();
    }

    private void shareWeather() {
        if (weatherData == null) {
            Toast.makeText(this, "Please wait for weather data to load", Toast.LENGTH_SHORT).show();
            return;
        }
        CurrentConditions current = weatherData.getCurrentConditions();
        String cityDateTime = binding.cityDateTime.getText().toString();
        String cityName = cityDateTime.split(",")[0].trim();
        double temp = currentUnit.equals("C") ? WeatherUtils.convertTemp(current.getTemp(), true) : current.getTemp();
        String shareText = String.format("Current weather in %s: %.0f°%s\n%s\nFeels like: %.0f°%s\nHumidity: %.0f%%\nWind: %s %.0f mph", cityName, temp, currentUnit, current.getConditions(), currentUnit.equals("C") ? WeatherUtils.convertTemp(current.getFeelslike(), true) : current.getFeelslike(), currentUnit, current.getHumidity(), WeatherUtils.getDirection(current.getWinddir()), current.getWindspeed());
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Weather Update");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share Weather"));
    }

    private void resetToActualLocation() {
        isActualLocation = true;
        requestLocationAndLoadWeather();
    }

    private void showOnMap() {
        if (weatherData != null) {
            double lat = weatherData.getLatitude();
            double lon = weatherData.getLongitude();
            String uri = "geo:" + lat + "," + lon + "?q=" + lat + "," + lon;
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Please wait for weather data to load", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
    }
}
