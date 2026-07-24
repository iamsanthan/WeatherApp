package com.example.weathersapp;

public class HourlyWeather {
    private String datetime;
    private long datetimeEpoch;
    private double temp;
    private String conditions;
    private String icon;
    
    public HourlyWeather(String datetime, long datetimeEpoch, double temp, String conditions, String icon) {
        this.datetime = datetime;
        this.datetimeEpoch = datetimeEpoch;
        this.temp = temp;
        this.conditions = conditions;
        this.icon = icon;
    }
    
    public String getDatetime() {
        return datetime;
    }
    
    public long getDatetimeEpoch() {
        return datetimeEpoch;
    }
    
    public double getTemp() {
        return temp;
    }
    
    public void setTemp(double temp) {
        this.temp = temp;
    }
    
    public String getConditions() {
        return conditions;
    }
    
    public String getIcon() {
        return icon;
    }
}
