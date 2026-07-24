package com.example.weathersapp;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weathersapp.databinding.DailyItemBinding;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class DailyWeatherAdapter extends RecyclerView.Adapter<DailyWeatherAdapter.ViewHolder> {
    private ArrayList<DayWeather> dailyList;
    private String unitSymbol;

    public DailyWeatherAdapter(ArrayList<DayWeather> dailyList, String unitSymbol) {
        this.dailyList = dailyList;
        this.unitSymbol = unitSymbol;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        DailyItemBinding binding = DailyItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DayWeather day = dailyList.get(position);
        String dayName = getDayName(day.getDatetimeEpoch(), position);
        holder.binding.dailyDay.setText(dayName);
        String dateText = WeatherUtils.formatDateShort(day.getDatetimeEpoch());
        holder.binding.dailyDate.setText(dateText);
        int iconId = WeatherUtils.getIconResourceId(day.getIcon());
        holder.binding.dailyIcon.setImageResource(iconId);
        String highLowText = String.format("%.0f° / %.0f°%s", day.getTempmax(), day.getTempmin(), unitSymbol);
        holder.binding.dailyHighLow.setText(highLowText);
        holder.binding.dailyDescription.setText(day.getDescription());
        String morningText = String.format("%.0f°", day.getMorningTemp());
        holder.binding.dailyMorning.setText(morningText);
        String afternoonText = String.format("%.0f°", day.getAfternoonTemp());
        holder.binding.dailyAfternoon.setText(afternoonText);
        String eveningText = String.format("%.0f°", day.getEveningTemp());
        holder.binding.dailyEvening.setText(eveningText);
        String nightText = String.format("%.0f°", day.getNightTemp());
        holder.binding.dailyNight.setText(nightText);
        String precipText = String.format("%.0f%%", day.getPrecipprob());
        holder.binding.dailyPrecip.setText(precipText);
        String uvText = String.valueOf(day.getUvindex());
        holder.binding.dailyUV.setText(uvText);
        ColorMaker.setColorGradient(holder.binding.dailyCardView, day.getTempmax(), unitSymbol);
    }

    @Override
    public int getItemCount() {
        return dailyList.size();
    }

    public void updateUnit(String newUnitSymbol) {
        this.unitSymbol = newUnitSymbol;
        notifyDataSetChanged();
    }

    private String getDayName(long epoch, int position) {
        if (position == 0) {
            return "Today";
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date(epoch * 1000));
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        if (calendar.get(Calendar.DAY_OF_YEAR) == tomorrow.get(Calendar.DAY_OF_YEAR) && calendar.get(Calendar.YEAR) == tomorrow.get(Calendar.YEAR)) {
            return "Tomorrow";
        }
        return WeatherUtils.getDayName(epoch, position);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final DailyItemBinding binding;
        ViewHolder(DailyItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}