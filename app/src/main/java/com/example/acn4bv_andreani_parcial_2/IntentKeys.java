package com.example.acn4bv_andreani_parcial_2;

/**
 * Claves compartidas para extras entre activities y SharedPreferences.
 */
public final class IntentKeys {

    public static final String EXTRA_USER_NAME = "extra_user_name";
    public static final String EXTRA_USER_EMAIL = "extra_user_email";
    public static final String EXTRA_SELECTED_DATE = "extra_selected_date";
    public static final String EXTRA_HABIT = "extra_habit";

    public static final String PREF_NAME = "MyTaskAppPrefs";
    public static final String PREF_USER_NAME = "userName";
    public static final String PREF_DARK_MODE = "darkModeEnabled";

    /** Formato con el que se guardan las fechas de las tareas en SQLite. */
    public static final String DB_DATE_PATTERN = "yyyy-MM-dd";

    private IntentKeys() {
    }
}
