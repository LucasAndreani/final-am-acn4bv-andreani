package com.example.acn4bv_andreani_parcial_2.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

/**
 * Hábito sugerido que vive en la colección "habits" de Firestore.
 * Implementa Parcelable para poder enviarlo completo como extra entre activities.
 */
public class Habit implements Parcelable {

    private String id;
    private String title;
    private String description;
    private String category;
    private String suggestedTime;
    private String imageUrl;
    private int durationMinutes;
    private int order;

    // Firestore necesita un constructor vacío para mapear documentos con toObject()
    public Habit() {
    }

    public Habit(String id, String title, String description, String category,
                 String suggestedTime, String imageUrl, int durationMinutes, int order) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.suggestedTime = suggestedTime;
        this.imageUrl = imageUrl;
        this.durationMinutes = durationMinutes;
        this.order = order;
    }

    protected Habit(Parcel in) {
        id = in.readString();
        title = in.readString();
        description = in.readString();
        category = in.readString();
        suggestedTime = in.readString();
        imageUrl = in.readString();
        durationMinutes = in.readInt();
        order = in.readInt();
    }

    public static final Creator<Habit> CREATOR = new Creator<Habit>() {
        @Override
        public Habit createFromParcel(Parcel in) {
            return new Habit(in);
        }

        @Override
        public Habit[] newArray(int size) {
            return new Habit[size];
        }
    };

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(category);
        dest.writeString(suggestedTime);
        dest.writeString(imageUrl);
        dest.writeInt(durationMinutes);
        dest.writeInt(order);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSuggestedTime() { return suggestedTime; }
    public void setSuggestedTime(String suggestedTime) { this.suggestedTime = suggestedTime; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public int getOrder() { return order; }
    public void setOrder(int order) { this.order = order; }

    /** Convierte el hábito en una tarea de la agenda local para la fecha indicada. */
    public Task toTask(String date) {
        return new Task(title, description, suggestedTime, date);
    }
}
