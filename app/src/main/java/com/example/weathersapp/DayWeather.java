package com.example.weathersapp;

import java.util.ArrayList;

public class DayWeather {
    private String datetime;
    private long datetimeEpoch;
    private double tempmax;
    private double tempmin;
    private double temp;
    private String description;
    private String icon;
    private double precipprob;
    private int uvindex;
    private ArrayList<HourlyWeather> hours;
    private double morningTemp;
    private double afternoonTemp;
    private double eveningTemp;
    private double nightTemp;
    
    public DayWeather(String datetime, long datetimeEpoch, double tempmax, double tempmin, double temp, String description, String icon, double precipprob, int uvindex) {
        this.datetime = datetime;
        this.datetimeEpoch = datetimeEpoch;
        this.tempmax = tempmax;
        this.tempmin = tempmin;
        this.temp = temp;
        this.description = description;
        this.icon = icon;
        this.precipprob = precipprob;
        this.uvindex = uvindex;
        this.hours = new ArrayList<>();
    }
    
    public String getDatetime() {
        return datetime;
    }
    
    public long getDatetimeEpoch() {
        return datetimeEpoch;
    }
    
    public double getTempmax() {
        return tempmax;
    }
    
    public void setTempmax(double tempmax) {
        this.tempmax = tempmax;
    }
    
    public double getTempmin() {
        return tempmin;
    }
    
    public void setTempmin(double tempmin) {
        this.tempmin = tempmin;
    }
    
    public double getTemp() {
        return temp;
    }
    
    public void setTemp(double temp) {
        this.temp = temp;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public double getPrecipprob() {
        return precipprob;
    }
    
    public int getUvindex() {
        return uvindex;
    }
    
    public ArrayList<HourlyWeather> getHours() {
        return hours;
    }
    
    public void setHours(ArrayList<HourlyWeather> hours) {
        this.hours = hours;
    }
    
    public double getMorningTemp() {
        return morningTemp;
    }
    
    public void setMorningTemp(double morningTemp) {
        this.morningTemp = morningTemp;
    }
    
    public double getAfternoonTemp() {
        return afternoonTemp;
    }
    
    public void setAfternoonTemp(double afternoonTemp) {
        this.afternoonTemp = afternoonTemp;
    }
    
    public double getEveningTemp() {
        return eveningTemp;
    }
    
    public void setEveningTemp(double eveningTemp) {
        this.eveningTemp = eveningTemp;
    }
    
    public double getNightTemp() {
        return nightTemp;
    }
    
    public void setNightTemp(double nightTemp) {
        this.nightTemp = nightTemp;
    }
}
