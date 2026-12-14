package com.lovecharm.backend;

import java.util.List;

/** Verificación final del nivel (Teorema 1): W(M) <= W(M*) <= Σ y(x). */
public record Resultado(
        boolean valido,
        List<Par> emparejamientoJugador, double pesoJugador,
        List<Par> emparejamientoOptimo, double pesoOptimo,
        int cotaSuperior, double eficiencia, boolean esOptimo) {}
