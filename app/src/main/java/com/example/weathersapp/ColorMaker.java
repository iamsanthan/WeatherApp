package com.example.weathersapp;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

public class ColorMaker {

    public static void setColorGradient(View view, double temperature, String unit) {
        int color1, color2;
        if (unit.equals("C")) {
            temperature = (temperature * 9 / 5) + 32;
        }
        int temp = Integer.parseInt(String.format("%.0f", temperature));
        if (temp <= 0) {
            color1 = Color.rgb(0, 0, 139);
            color2 = Color.rgb(0, 0, 200);
        } else if (temp < 32) {
            color1 = Color.rgb(30, 144, 255);
            color2 = Color.rgb(0, 191, 255);
        } else if (temp < 50) {
            color1 = Color.rgb(135, 206, 250);
            color2 = Color.rgb(176, 224, 230);
        } else if (temp < 65) {
            color1 = Color.rgb(144, 238, 144);
            color2 = Color.rgb(60, 179, 113);
        } else if (temp < 80) {
            color1 = Color.rgb(50, 205, 50);
            color2 = Color.rgb(34, 139, 34);
        } else if (temp < 95) {
            color1 = Color.rgb(255, 215, 0);
            color2 = Color.rgb(255, 140, 0);
        } else if (temp < 110) {
            color1 = Color.rgb(255, 99, 71);
            color2 = Color.rgb(255, 69, 0);
        } else {
            color1 = Color.rgb(178, 34, 34);
            color2 = Color.rgb(139, 0, 0);
        }
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{color1, color2});
        view.setBackground(gradientDrawable);
    }
}