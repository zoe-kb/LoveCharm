package com.lovecharm.backend;

import java.util.*;

/**
 * Fachada del backend: la ÚNICA clase que usa el frontend.
 * Mantiene el estado de la partida con una estructura de conjuntos disjuntos.
 */
public class GameService {
    public static final int TOTAL_NIVELES = 3;

    private int nivel = 1;
    private GrafoBipartito grafo;
    private DisjointSet dsu;
    private final List<Par> pares = new ArrayList<>();
    private final Map<String, String> parejaPrevia = new HashMap<>();

    public GameService() { nuevoNivel(); }

    public void nuevoNivel() {
        nivel = 1;
        parejaPrevia.clear();
        grafo = NivelFactory.nivelUno();
        reiniciar();
    }

    /** Avanza al siguiente nivel usando las parejas elegidas en el nivel actual. */
    public boolean siguienteNivel() {
        if (!completo() || !tieneSiguienteNivel()) return false;
        Map<String, String> nombres = new HashMap<>();
        grafo.grupoA().forEach(p -> nombres.put(p.id(), p.nombre()));
        grafo.grupoB().forEach(p -> nombres.put(p.id(), p.nombre()));
        List<Par> prevPares = List.copyOf(pares);
        nivel++;
        grafo = NivelFactory.siguienteNivel(nivel, grafo, prevPares);
        parejaPrevia.clear();
        for (int i = 0; i < grafo.grupoA().size() && i < prevPares.size(); i++) {
            Par p = prevPares.get(i);
            String pareja = nombres.getOrDefault(p.idA(), p.idA()) + " ♥ " + nombres.getOrDefault(p.idB(), p.idB());
            parejaPrevia.put(grafo.grupoA().get(i).id(), pareja);
        }
        int shift = nivel == 2 ? 2 : 1;
        for (int j = 0; j < grafo.grupoB().size() && !prevPares.isEmpty(); j++) {
            Par p = prevPares.get((j + shift) % prevPares.size());
            String pareja = nombres.getOrDefault(p.idA(), p.idA()) + " ♥ " + nombres.getOrDefault(p.idB(), p.idB());
            parejaPrevia.put(grafo.grupoB().get(j).id(), pareja);
        }
        reiniciar();
        return true;
    }

    public void reiniciar() {
        pares.clear();
        reconstruirDsu();
    }

    private void reconstruirDsu() {
        List<String> ids = new ArrayList<>();
        grafo.grupoA().forEach(p -> ids.add(p.id()));
        grafo.grupoB().forEach(p -> ids.add(p.id()));
        dsu = new DisjointSet(ids);
        for (Par p : pares) dsu.union(p.idA(), p.idB());
    }

    // ---------- consultas ----------
    public int nivel() { return nivel; }
    public int totalNiveles() { return TOTAL_NIVELES; }
    public boolean tieneSiguienteNivel() { return nivel < TOTAL_NIVELES; }
    public String parejaPrevia(String id) { return parejaPrevia.get(id); }
    public List<Personaje> grupoA() { return grafo.grupoA(); }
    public List<Personaje> grupoB() { return grafo.grupoB(); }
    public List<Par> pares() { return List.copyOf(pares); }
    public boolean estaLibre(String id) { return dsu.estaLibre(id); }
    public boolean completo() { return pares.size() == grafo.n(); }
    public int cotaSuperior() { return grafo.cotaSuperior(); }
    public double pesoActual() { return pares.stream().mapToDouble(Par::peso).sum(); }
    public Set<String> comunes(String a, String b) { return grafo.caracteristicasComunes(a, b); }
    public double compatibilidad(String a, String b) { return grafo.compatibilidad(a, b); }
    public double peso(String a, String b) { return grafo.peso(a, b); }

    // ---------- acciones ----------
    /** @return el par creado, o empty si algún personaje no existe, está repetido o ya fue emparejado. */
    public Optional<Par> emparejar(String idA, String idB) {
        if (grafo.indiceA(idA) < 0 || grafo.indiceB(idB) < 0) return Optional.empty();
        if (!dsu.estaLibre(idA) || !dsu.estaLibre(idB)) return Optional.empty();
        dsu.union(idA, idB);
        Par p = new Par(idA, idB, grafo.peso(idA, idB), grafo.compatibilidad(idA, idB));
        pares.add(p);
        return Optional.of(p);
    }

    public boolean deshacer() {
        if (pares.isEmpty()) return false;
        pares.remove(pares.size() - 1);
        reconstruirDsu();
        return true;
    }

    /** Solo disponible con el nivel completo. */
    public Resultado evaluar() {
        if (!completo()) throw new IllegalStateException("El nivel aún no está completo.");
        boolean valido = dsu.componentes() == grafo.n() && dsu.todosPares();
        int[] opt = grafo.emparejamientoOptimo();
        List<Par> parOpt = new ArrayList<>();
        double wOpt = 0;
        for (int i = 0; i < opt.length; i++) {
            String a = grafo.grupoA().get(i).id(), b = grafo.grupoB().get(opt[i]).id();
            parOpt.add(new Par(a, b, grafo.peso(a, b), grafo.compatibilidad(a, b)));
            wOpt += grafo.peso(a, b);
        }
        double wJ = pesoActual();
        double efic = Math.round(wJ / wOpt * 1000) / 10.0;
        return new Resultado(valido, pares(), wJ, parOpt, wOpt, grafo.cotaSuperior(), efic,
                Math.abs(wJ - wOpt) < 1e-9);
    }
}
