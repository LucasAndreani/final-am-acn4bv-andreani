package com.example.acn4bv_andreani_parcial_2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.acn4bv_andreani_parcial_2.model.Habit;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter del catálogo de hábitos. Descarga la imagen de cada hábito desde su URL con Glide.
 */
public class HabitsAdapter extends RecyclerView.Adapter<HabitsAdapter.HabitViewHolder> {

    public interface OnHabitClickListener {
        void onHabitClick(Habit habit);
    }

    private final List<Habit> habits = new ArrayList<>();
    private final OnHabitClickListener listener;

    public HabitsAdapter(OnHabitClickListener listener) {
        this.listener = listener;
    }

    public void setHabits(List<Habit> newHabits) {
        habits.clear();
        habits.addAll(newHabits);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habits.get(position);

        holder.tvTitle.setText(habit.getTitle());
        holder.tvCategory.setText(habit.getCategory());
        holder.tvDescription.setText(habit.getDescription());
        holder.tvTime.setText(holder.itemView.getContext().getString(
                R.string.habit_time_duration_template, habit.getSuggestedTime(), habit.getDurationMinutes()));

        Glide.with(holder.ivImage)
                .load(habit.getImageUrl())
                .placeholder(R.drawable.bg_image_placeholder)
                .error(R.drawable.ic_task_default)
                .centerCrop()
                .into(holder.ivImage);

        holder.itemView.setOnClickListener(v -> listener.onHabitClick(habit));
    }

    @Override
    public int getItemCount() {
        return habits.size();
    }

    static class HabitViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImage;
        final TextView tvTitle;
        final TextView tvCategory;
        final TextView tvTime;
        final TextView tvDescription;

        HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_habit_image);
            tvTitle = itemView.findViewById(R.id.tv_habit_title);
            tvCategory = itemView.findViewById(R.id.tv_habit_category);
            tvTime = itemView.findViewById(R.id.tv_habit_time);
            tvDescription = itemView.findViewById(R.id.tv_habit_description);
        }
    }
}
