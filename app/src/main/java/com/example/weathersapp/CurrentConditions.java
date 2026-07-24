package com.example.weathersapp;

public class CurrentConditions {
    private double temp;
    private double feelslike;
    private double humidity;
    private int uvindex;
    private double windspeed;
    private double winddir;
    private Double windgust;
    private double visibility;
    private double cloudcover;
    private String conditions;
    private String icon;
    private long sunriseEpoch;
    private long sunsetEpoch;
    
    public CurrentConditions(double temp, double feelslike, double humidity, int uvindex, double windspeed, double winddir, Double windgust, double visibility, double cloudcover, String conditions, String icon, long sunriseEpoch, long sunsetEpoch) {
        this.temp = temp;
        this.feelslike = feelslike;
        this.humidity = humidity;
        this.uvindex = uvindex;
        this.windspeed = windspeed;
        this.winddir = winddir;
        this.windgust = windgust;
        this.visibility = visibility;
        this.cloudcover = cloudcover;
        this.conditions = conditions;
        this.icon = icon;
        this.sunriseEpoch = sunriseEpoch;
        this.sunsetEpoch = sunsetEpoch;
    }
    
    public double getTemp() {
        return temp;
    }
    
    public void setTemp(double temp) {
        this.temp = temp;
    }
    
    public double getFeelslike() {
        return feelslike;
    }
    
    public void setFeelslike(double feelslike) {
        this.feelslike = feelslike;
    }
    
    public double getHumidity() {
        return humidity;
    }
    
    public int getUvindex() {
        return uvindex;
    }
    
    public double getWindspeed() {
        return windspeed;
    }
    
    public double getWinddir() {
        return winddir;
    }
    
    public Double getWindgust() {
        return windgust;
    }
    
    public double getVisibility() {
        return visibility;
    }
    
    public double getCloudcover() {
        return cloudcover;
    }
    
    public String getConditions() {
        return conditions;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public long getSunriseEpoch() {
        return sunriseEpoch;
    }
    
    public long getSunsetEpoch() {
        return sunsetEpoch;
    }
}
