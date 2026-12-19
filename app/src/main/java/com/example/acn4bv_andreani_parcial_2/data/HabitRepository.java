package com.example.acn4bv_andreani_parcial_2.data;

import com.example.acn4bv_andreani_parcial_2.model.Habit;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

/**
 * Lee la colección "habits" de Firestore. Si la colección está vacía
 * (primer uso del proyecto) la carga con el catálogo inicial.
 */
public class HabitRepository {

    public static final String HABITS_COLLECTION = "habits";
    private static final String FIELD_ORDER = "order";

    private final FirebaseFirestore firestore;

    public HabitRepository() {
        firestore = FirebaseFirestore.getInstance();
    }

    public void getHabits(DataCallback<List<Habit>> callback) {
        firestore.collection(HABITS_COLLECTION)
                .orderBy(FIELD_ORDER, Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        seedCatalog(callback);
                        return;
                    }
                    List<Habit> habits = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        Habit habit = document.toObject(Habit.class);
                        if (habit != null) {
                            habit.setId(document.getId());
                            habits.add(habit);
                        }
                    }
                    callback.onSuccess(habits);
                })
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }

    private void seedCatalog(DataCallback<List<Habit>> callback) {
        List<Habit> defaults = HabitCatalog.defaultHabits();
        WriteBatch batch = firestore.batch();
        for (Habit habit : defaults) {
            batch.set(firestore.collection(HABITS_COLLECTION).document(habit.getId()), habit);
        }
        batch.commit()
                .addOnSuccessListener(unused -> callback.onSuccess(defaults))
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }
}
