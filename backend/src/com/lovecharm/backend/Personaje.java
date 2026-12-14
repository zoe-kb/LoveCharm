package com.lovecharm.backend;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Vértice x de A o B. Máximo 3 características con valor numérico. */
public record Personaje(String id, String nombre, String grupo, Map<String, Integer> caracteristicas) {

    public Personaje {
        if (caracteristicas.size() > 3)
            throw new IllegalArgumentException("Un personaje puede tener máximo 3 características.");
        caracteristicas = Collections.unmodifiableMap(new LinkedHashMap<>(caracteristicas)); // conserva el orden
    }

    /** y(x): suma de los valores de sus características (Definición 2). */
    public int potencial() {
        return caracteristicas.values().stream().mapToInt(Integer::intValue).sum();
    }
}
