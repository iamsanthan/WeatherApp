package com.example.weathersapp;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weathersapp.databinding.HourlyItemBinding;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class HourlyWeatherAdapter extends RecyclerView.Adapter<HourlyWeatherAdapter.ViewHolder> {

    private ArrayList<HourlyWeather> hourlyList;
    private String unitSymbol;

    public HourlyWeatherAdapter(ArrayList<HourlyWeather> hourlyList, String unitSymbol) {
        this.hourlyList = hourlyList;
        this.unitSymbol = unitSymbol;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        HourlyItemBinding binding = HourlyItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HourlyWeather hourly = hourlyList.get(position);
        String dayName = getDayName(hourly.getDatetimeEpoch(), position);
        holder.binding.hourlyDay.setText(dayName);
        holder.binding.hourlyTime.setText(WeatherUtils.formatTime(hourly.getDatetimeEpoch()));
        int iconId = WeatherUtils.getIconResourceId(hourly.getIcon());
        holder.binding.hourlyIcon.setImageResource(iconId);
        String tempText = String.format("%.0f°%s", hourly.getTemp(), unitSymbol);
        holder.binding.hourlyTemp.setText(tempText);
        holder.binding.hourlyDescription.setText(hourly.getConditions());
        ColorMaker.setColorGradient(holder.binding.getRoot(), hourly.getTemp(), unitSymbol);
    }

    @Override
    public int getItemCount() {
        return hourlyList.size();
    }

    public void updateUnit(String newUnitSymbol) {
        this.unitSymbol = newUnitSymbol;
        notifyDataSetChanged();
    }

    private String getDayName(long epoch, int position) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date(epoch * 1000));
        Calendar today = Calendar.getInstance();
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        Calendar dayAfterTomorrow = Calendar.getInstance();
        dayAfterTomorrow.add(Calendar.DAY_OF_YEAR, 2);
        if (calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) && calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR)) {
            return "Today";
        } else if (calendar.get(Calendar.DAY_OF_YEAR) == tomorrow.get(Calendar.DAY_OF_YEAR) && calendar.get(Calendar.YEAR) == tomorrow.get(Calendar.YEAR)) {
            return "Tomorrow";
        } else {
            return WeatherUtils.getDayName(epoch, position);
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        HourlyItemBinding binding;
        ViewHolder(HourlyItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
