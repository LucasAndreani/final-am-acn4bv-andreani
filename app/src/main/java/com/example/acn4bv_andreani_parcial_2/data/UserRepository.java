package com.example.acn4bv_andreani_parcial_2.data;

import androidx.annotation.Nullable;

import com.example.acn4bv_andreani_parcial_2.model.UserProfile;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Centraliza Firebase Auth (login / registro / logout) y el documento
 * users/{uid} de Firestore con los datos personales del usuario.
 */
public class UserRepository {

    public static final String USERS_COLLECTION = "users";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_EMAIL = "email";
    private static final String FIELD_GOAL = "goal";
    private static final String FIELD_HABITS_ADDED = "habitsAdded";
    private static final String FIELD_ADDED_HABIT_IDS = "addedHabitIds";
    private static final String FIELD_CREATED_AT = "createdAt";
    private static final String FIELD_UPDATED_AT = "updatedAt";

    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;

    public UserRepository() {
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    public void login(String email, String password, DataCallback<FirebaseUser> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }

    /**
     * Crea la cuenta en Firebase Auth, guarda el documento del usuario en Firestore
     * y envía el email de verificación.
     */
    public void register(String name, String email, String password, DataCallback<FirebaseUser> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        callback.onError(null);
                        return;
                    }
                    user.sendEmailVerification();

                    Map<String, Object> data = new HashMap<>();
                    data.put(FIELD_NAME, name);
                    data.put(FIELD_EMAIL, email);
                    data.put(FIELD_GOAL, "");
                    data.put(FIELD_HABITS_ADDED, 0);
                    data.put(FIELD_CREATED_AT, FieldValue.serverTimestamp());

                    userDocument(user.getUid())
                            .set(data)
                            .addOnSuccessListener(unused -> callback.onSuccess(user))
                            .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
                })
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }

    public void sendPasswordReset(String email, DataCallback<Void> callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }

    /** Trae el documento users/{uid} del usuario logueado. */
    public void loadProfile(DataCallback<UserProfile> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError(null);
            return;
        }
        userDocument(user.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    UserProfile profile = snapshot.exists() ? snapshot.toObject(UserProfile.class) : null;
                    if (profile == null) {
                        profile = new UserProfile("", user.getEmail(), "");
                    }
                    if (profile.getEmail() == null || profile.getEmail().isEmpty()) {
                        profile.setEmail(user.getEmail());
                    }
                    callback.onSuccess(profile);
                })
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }

    /** Actualiza nombre y objetivo personal del usuario en Firestore. */
    public void updateProfile(String name, String goal, DataCallback<Void> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError(null);
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put(FIELD_NAME, name);
        data.put(FIELD_GOAL, goal);
        data.put(FIELD_EMAIL, user.getEmail());
        data.put(FIELD_UPDATED_AT, FieldValue.serverTimestamp());

        userDocument(user.getUid())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }

    /** Registra en Firestore que el usuario sumó un hábito del catálogo a su agenda. */
    public void registerHabitAdded(String habitId, DataCallback<Void> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError(null);
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put(FIELD_HABITS_ADDED, FieldValue.increment(1));
        data.put(FIELD_ADDED_HABIT_IDS, FieldValue.arrayUnion(habitId));

        userDocument(user.getUid())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }

    public void logout() {
        auth.signOut();
    }

    private DocumentReference userDocument(String uid) {
        return firestore.collection(USERS_COLLECTION).document(uid);
    }
}
