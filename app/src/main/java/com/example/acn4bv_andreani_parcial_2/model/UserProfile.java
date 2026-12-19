package com.example.acn4bv_andreani_parcial_2.model;

/**
 * Datos personales del usuario guardados en el documento users/{uid} de Firestore.
 */
public class UserProfile {

    private String name;
    private String email;
    private String goal;
    private long habitsAdded;

    // Constructor vacío requerido por Firestore
    public UserProfile() {
    }

    public UserProfile(String name, String email, String goal) {
        this.name = name;
        this.email = email;
        this.goal = goal;
        this.habitsAdded = 0;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public long getHabitsAdded() { return habitsAdded; }
    public void setHabitsAdded(long habitsAdded) { this.habitsAdded = habitsAdded; }
}
