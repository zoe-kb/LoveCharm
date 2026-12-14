package com.lovecharm.backend;

import java.util.HashMap;
import java.util.Map;

/**
 * Estructura de conjuntos disjuntos (Union-Find) con compresión de caminos y unión por tamaño.
 * Cada pareja formada une dos conjuntos unitarios; un emparejamiento perfecto es válido
 * si y solo si todos los conjuntos finales tienen exactamente 2 elementos.
 */
public class DisjointSet {
    private final Map<String, String> padre = new HashMap<>();
    private final Map<String, Integer> tamano = new HashMap<>();
    private int componentes;

    public DisjointSet(Iterable<String> elementos) {
        for (String e : elementos) {
            padre.put(e, e);
            tamano.put(e, 1);
            componentes++;
        }
    }

    public String find(String x) {
        String raiz = x;
        while (!padre.get(raiz).equals(raiz)) raiz = padre.get(raiz);
        while (!padre.get(x).equals(raiz)) { // compresión de caminos
            String sig = padre.get(x);
            padre.put(x, raiz);
            x = sig;
        }
        return raiz;
    }

    /** @return false si ya estaban en el mismo conjunto. */
    public boolean union(String a, String b) {
        String ra = find(a), rb = find(b);
        if (ra.equals(rb)) return false;
        if (tamano.get(ra) < tamano.get(rb)) { String t = ra; ra = rb; rb = t; }
        padre.put(rb, ra);
        tamano.put(ra, tamano.get(ra) + tamano.get(rb));
        componentes--;
        return true;
    }

    public int tamanoDe(String x) { return tamano.get(find(x)); }

    public int componentes() { return componentes; }

    /** Un personaje está libre si su conjunto sigue siendo unitario. */
    public boolean estaLibre(String x) { return tamanoDe(x) == 1; }

    /** Todos los conjuntos tienen tamaño 2 => emparejamiento perfecto. */
    public boolean todosPares() {
        return padre.keySet().stream().allMatch(x -> tamanoDe(x) == 2);
    }
}
