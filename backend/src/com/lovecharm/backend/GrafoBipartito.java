package com.lovecharm.backend;

import java.util.*;

/** G = (A ∪ B, E, w): grafo bipartito completo ponderado (Definición 1). */
public class GrafoBipartito {
    private final List<Personaje> A, B;
    private final Map<String, Integer> idxA = new HashMap<>(), idxB = new HashMap<>();
    private final double[][] w;

    public GrafoBipartito(List<Personaje> a, List<Personaje> b) {
        if (a.size() != b.size()) throw new IllegalArgumentException("|A| debe ser igual a |B|.");
        Set<String> ids = new HashSet<>();
        a.forEach(p -> ids.add(p.id()));
        for (Personaje p : b)
            if (!ids.add(p.id())) throw new IllegalArgumentException("A y B deben ser disjuntos: " + p.id());
        this.A = List.copyOf(a);
        this.B = List.copyOf(b);
        for (int i = 0; i < A.size(); i++) idxA.put(A.get(i).id(), i);
        for (int j = 0; j < B.size(); j++) idxB.put(B.get(j).id(), j);
        w = new double[n()][n()];
        for (int i = 0; i < n(); i++)
            for (int j = 0; j < n(); j++) w[i][j] = calcularPeso(A.get(i), B.get(j));
    }

    public int n() { return A.size(); }
    public List<Personaje> grupoA() { return A; }
    public List<Personaje> grupoB() { return B; }
    public int indiceA(String id) { return idxA.getOrDefault(id, -1); }
    public int indiceB(String id) { return idxB.getOrDefault(id, -1); }

    /** Definición 3, acotado para garantizar w(u,v) <= y(u)+y(v) (Definición 5). */
    private double calcularPeso(Personaje u, Personaje v) {
        int techo = u.potencial() + v.potencial();
        double bono = 0;
        for (String c : u.caracteristicas().keySet())
            if (v.caracteristicas().containsKey(c))
                bono += u.caracteristicas().get(c) + v.caracteristicas().get(c);
        double peso = 0.5 * techo + 0.5 * bono;
        return Math.min(Math.round(peso * 100) / 100.0, techo);
    }

    public double peso(int i, int j) { return w[i][j]; }
    public double peso(String idA, String idB) { return w[idxA.get(idA)][idxB.get(idB)]; }

    public double compatibilidad(String idA, String idB) {
        double techo = A.get(idxA.get(idA)).potencial() + B.get(idxB.get(idB)).potencial();
        return Math.round(peso(idA, idB) / techo * 1000) / 10.0;
    }

    public Set<String> caracteristicasComunes(String idA, String idB) {
        Set<String> s = new TreeSet<>(A.get(idxA.get(idA)).caracteristicas().keySet());
        s.retainAll(B.get(idxB.get(idB)).caracteristicas().keySet());
        return s;
    }

    /** Σ y(x): cota superior del Teorema 1. */
    public int cotaSuperior() {
        return A.stream().mapToInt(Personaje::potencial).sum()
             + B.stream().mapToInt(Personaje::potencial).sum();
    }

    /**
     * Emparejamiento perfecto de peso máximo (algoritmo húngaro, O(n^3)).
     * @return asignacion[i] = j  (A_i con B_j)
     */
    public int[] emparejamientoOptimo() {
        int n = n();
        double[] u = new double[n + 1], v = new double[n + 1];
        int[] p = new int[n + 1], way = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            p[0] = i;
            int j0 = 0;
            double[] minv = new double[n + 1];
            boolean[] usado = new boolean[n + 1];
            Arrays.fill(minv, Double.MAX_VALUE);
            do {
                usado[j0] = true;
                int i0 = p[j0], j1 = 0;
                double delta = Double.MAX_VALUE;
                for (int j = 1; j <= n; j++) {
                    if (usado[j]) continue;
                    double cur = -w[i0 - 1][j - 1] - u[i0] - v[j]; // minimizar -w = maximizar w
                    if (cur < minv[j]) { minv[j] = cur; way[j] = j0; }
                    if (minv[j] < delta) { delta = minv[j]; j1 = j; }
                }
                for (int j = 0; j <= n; j++) {
                    if (usado[j]) { u[p[j]] += delta; v[j] -= delta; }
                    else minv[j] -= delta;
                }
                j0 = j1;
            } while (p[j0] != 0);
            do { int j1 = way[j0]; p[j0] = p[j1]; j0 = j1; } while (j0 != 0);
        }
        int[] res = new int[n];
        for (int j = 1; j <= n; j++) res[p[j] - 1] = j - 1;
        return res;
    }
}
