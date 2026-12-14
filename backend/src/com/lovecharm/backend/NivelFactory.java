package com.lovecharm.backend;

import java.util.*;

/** Fábrica de niveles. El nivel 1 replica el del prototipo en Python. */
public final class NivelFactory {
    private NivelFactory() {}

    private static Map<String, Integer> r(Object... kv) {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], (Integer) kv[i + 1]);
        return m;
    }

    public static GrafoBipartito nivelUno() {
        List<Personaje> a = List.of(
            new Personaje("A1", "Aria",   "A", r("Música", 10, "Aventura", 8, "Empatía", 7)),
            new Personaje("A2", "Bruno",  "A", r("Lectura", 9, "Café", 6, "Calma", 10)),
            new Personaje("A3", "Camila", "A", r("Deporte", 10, "Viajes", 9)),
            new Personaje("A4", "Dante",  "A", r("Arte", 8, "Música", 9, "Humor", 8)),
            new Personaje("A5", "Elena",  "A", r("Ciencia", 10, "Lectura", 8, "Ajedrez", 7)));
        List<Personaje> b = List.of(
            new Personaje("B1", "Félix",  "B", r("Calma", 9, "Lectura", 10, "Té", 6)),
            new Personaje("B2", "Gala",   "B", r("Música", 9, "Arte", 10, "Humor", 7)),
            new Personaje("B3", "Héctor", "B", r("Ajedrez", 9, "Ciencia", 9, "Café", 7)),
            new Personaje("B4", "Iris",   "B", r("Viajes", 10, "Aventura", 9, "Deporte", 8)),
            new Personaje("B5", "Julián", "B", r("Empatía", 10, "Música", 8, "Viajes", 7)));
        return new GrafoBipartito(a, b);
    }
}
