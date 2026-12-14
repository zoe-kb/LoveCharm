package com.lovecharm.backend;

/** Arista del emparejamiento elegida por el jugador, con su peso y compatibilidad. */
public record Par(String idA, String idB, double peso, double compatibilidad) {}
