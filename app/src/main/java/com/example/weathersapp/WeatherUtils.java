package com.example.weathersapp;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class WeatherUtils {
    
    public static int getIconResourceId(String iconName) {
        if (iconName == null || iconName.isEmpty()) {
            return R.mipmap.ic_launcher;
        }
        String icon = iconName.replace("-", "_");
        int iconID = getId(icon, R.drawable.class);
        if (iconID == 0) {
            iconID = R.mipmap.ic_launcher;
        }
        return iconID;
    }
    
    public static int getId(String resourceName, Class<?> c) {
        try {
            Field idField = c.getDeclaredField(resourceName);
            return idField.getInt(idField);
        } catch (Exception e) {
            return 0;
        }
    }
    
    public static String getDirection(double degrees) {
        if (degrees >= 337.5 || degrees < 22.5)
            return "N";
        if (degrees >= 22.5 && degrees < 67.5)
            return "NE";
        if (degrees >= 67.5 && degrees < 112.5)
            return "E";
        if (degrees >= 112.5 && degrees < 157.5)
            return "SE";
        if (degrees >= 157.5 && degrees < 202.5)
            return "S";
        if (degrees >= 202.5 && degrees < 247.5)
            return "SW";
        if (degrees >= 247.5 && degrees < 292.5)
            return "W";
        if (degrees >= 292.5 && degrees < 337.5)
            return "NW";
        return "X";
    }
    
    public static String formatTime(long epoch) {
        Date date = new Date(epoch * 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone(MainActivity.getTimezone()));
        return sdf.format(date);
    }
    
    public static String formatDate(long epoch) {
        Date date = new Date(epoch * 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMM d", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone(MainActivity.getTimezone()));
        return sdf.format(date);
    }
    
    public static String formatDateShort(long epoch) {
        Date date = new Date(epoch * 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone(MainActivity.getTimezone()));
        return sdf.format(date);
    }
    
    public static String getDayName(long epoch, int index) {
        if (index == 0) {
            return "Today";
        }
        Date date = new Date(epoch * 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone(MainActivity.getTimezone()));
        return sdf.format(date);
    }
    
    public static double convertTemp(double temp, boolean toC) {
        if (toC) {
            return (temp - 32) * 5 / 9;
        } else {
            return (temp * 9 / 5) + 32;
        }
    }
}
