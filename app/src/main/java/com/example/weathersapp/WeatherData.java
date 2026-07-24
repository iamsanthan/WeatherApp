package com.example.weathersapp;

import java.util.ArrayList;

public class WeatherData {
    private double latitude;
    private double longitude;
    private String resolvedAddress;
    private CurrentConditions currentConditions;
    private ArrayList<DayWeather> days;
    
    public WeatherData(double latitude, double longitude, String resolvedAddress) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.resolvedAddress = resolvedAddress;
        this.days = new ArrayList<>();
    }
    
    public double getLatitude() {
        return latitude;
    }
    
    public double getLongitude() {
        return longitude;
    }
    
    public String getResolvedAddress() {
        return resolvedAddress;
    }
    
    public CurrentConditions getCurrentConditions() {
        return currentConditions;
    }
    
    public void setCurrentConditions(CurrentConditions currentConditions) {
        this.currentConditions = currentConditions;
    }
    
    public ArrayList<DayWeather> getDays() {
        return days;
    }
    
    public void setDays(ArrayList<DayWeather> days) {
        this.days = days;
    }
}
