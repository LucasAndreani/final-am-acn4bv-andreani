package com.example.acn4bv_andreani_parcial_2.data;

import com.example.acn4bv_andreani_parcial_2.model.Habit;

import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo inicial de hábitos que se sube a Firestore la primera vez
 * que la colección "habits" está vacía. Las imágenes se descargan desde URL.
 */
public final class HabitCatalog {

    private static final String IMAGE_BASE = "https://images.unsplash.com/";
    private static final String IMAGE_PARAMS = "?w=900&q=80&auto=format&fit=crop";

    private HabitCatalog() {
    }

    public static List<Habit> defaultHabits() {
        List<Habit> habits = new ArrayList<>();
        habits.add(new Habit("amanecer", "Recibir la luz de la mañana",
                "Salí al balcón o a la vereda durante 10 minutos apenas te levantás. La luz natural temprano ayuda a regular el reloj biológico y mejora la calidad del sueño a la noche.",
                "Bienestar", "06:45", image("photo-1499209974431-9dddcece7f88"), 10, 1));
        habits.add(new Habit("meditacion", "Meditación guiada",
                "Sentate en un lugar tranquilo, cerrá los ojos y concentrate en la respiración. Diez minutos diarios alcanzan para bajar el estrés y mejorar la concentración.",
                "Mente", "07:00", image("photo-1506126613408-eca07ce68773"), 10, 2));
        habits.add(new Habit("yoga", "Estiramiento y yoga",
                "Una rutina corta de saludos al sol y estiramientos de cadera y espalda. Ideal para despertar el cuerpo y prevenir dolores por estar sentado.",
                "Movimiento", "07:20", image("photo-1544367567-0f2fcb009e0b"), 15, 3));
        habits.add(new Habit("desayuno", "Desayuno completo",
                "Armá un plato con proteína (huevo o yogur), una fruta y algún cereal integral. Desayunar bien evita picotear a media mañana.",
                "Alimentación", "08:00", image("photo-1490645935967-10de6ba17061"), 20, 4));
        habits.add(new Habit("hidratacion", "Hidratación y fruta",
                "Tomá un vaso grande de agua y comé una fruta de estación. Llevar una botella reutilizable ayuda a llegar a los 2 litros diarios.",
                "Alimentación", "11:00", image("photo-1515023115689-589c33041d3c"), 5, 5));
        habits.add(new Habit("almuerzo", "Almuerzo con verduras",
                "Que la mitad del plato sean verduras de distintos colores, un cuarto proteína y un cuarto carbohidratos. Comé sin pantallas y despacio.",
                "Alimentación", "13:00", image("photo-1512621776951-a57141f2eefd"), 30, 6));
        habits.add(new Habit("estudio", "Bloque de estudio en grupo",
                "Juntate con compañeros a repasar un tema. Explicarle a otro lo que aprendiste es una de las mejores formas de fijar conocimientos.",
                "Estudio", "16:00", image("photo-1523240795612-9a054b0db644"), 60, 7));
        habits.add(new Habit("pausa_social", "Pausa con amigos",
                "Un café o una charla corta con alguien que aprecies. Las relaciones sociales son uno de los factores que más influyen en el bienestar.",
                "Bienestar", "17:30", image("photo-1495474472287-4d71bcdd2085"), 30, 8));
        habits.add(new Habit("escaleras", "Caminar y subir escaleras",
                "Sumá 30 minutos de caminata rápida y elegí las escaleras en lugar del ascensor. Es una forma simple de llegar al movimiento diario recomendado.",
                "Movimiento", "18:30", image("photo-1476480862126-209bfaa8edc8"), 30, 9));
        habits.add(new Habit("fuerza", "Entrenamiento de fuerza",
                "Dos o tres veces por semana trabajá los grandes grupos musculares: sentadillas, peso muerto y empujes. Empezá con poco peso y buena técnica.",
                "Movimiento", "19:00", image("photo-1517836357463-d25dfeac3438"), 45, 10));
        habits.add(new Habit("core", "Rutina de abdominales",
                "Plancha, abdominales cortos y bicho muerto: tres vueltas de 40 segundos cada ejercicio. Fortalecer el core mejora la postura.",
                "Movimiento", "19:45", image("photo-1571019613454-1cb2f99b2d8b"), 15, 11));
        habits.add(new Habit("diario", "Escribir un diario",
                "Antes de dormir anotá tres cosas que salieron bien en el día y una que quieras mejorar. Ayuda a cerrar el día y ordenar ideas.",
                "Mente", "22:00", image("photo-1434030216411-0b793f4b4173"), 10, 12));
        habits.add(new Habit("dormir", "Dormir 8 horas",
                "Apagá pantallas 30 minutos antes de acostarte y mantené un horario fijo. Dormir entre 7 y 9 horas mejora la memoria y el humor.",
                "Descanso", "23:00", image("photo-1541781774459-bb2af2f05b55"), 480, 13));
        return habits;
    }

    private static String image(String photoId) {
        return IMAGE_BASE + photoId + IMAGE_PARAMS;
    }
}
