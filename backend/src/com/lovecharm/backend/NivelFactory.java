package com.lovecharm.backend;

import java.util.*;

/** Fábrica de niveles. El nivel 1 replica el del prototipo en Python; los niveles 2 y 3 evolucionan según las parejas elegidas. */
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

    /**
     * Genera el siguiente nivel (2 o 3) a partir del grafo anterior y las parejas elegidas por el jugador.
     * Las características compartidas se fortalecen y cada personaje adopta influencia del rasgo principal de su pareja.
     */
    public static GrafoBipartito siguienteNivel(int nivel, GrafoBipartito anterior, List<Par> paresElegidos) {
        Map<String, Personaje> mapaA = new HashMap<>(), mapaB = new HashMap<>();
        anterior.grupoA().forEach(p -> mapaA.put(p.id(), p));
        anterior.grupoB().forEach(p -> mapaB.put(p.id(), p));

        Map<String, Personaje> nuevosA = new HashMap<>(), nuevosB = new HashMap<>();
        for (Par par : paresElegidos) {
            Personaje pa = mapaA.get(par.idA());
            Personaje pb = mapaB.get(par.idB());
            if (pa != null && pb != null) {
                nuevosA.put(pa.id(), evolucionar(pa, pb, nivel));
                nuevosB.put(pb.id(), evolucionar(pb, pa, nivel));
            }
        }

        List<Personaje> a = anterior.grupoA().stream().map(p -> nuevosA.getOrDefault(p.id(), p)).toList();
        List<Personaje> b = anterior.grupoB().stream().map(p -> nuevosB.getOrDefault(p.id(), p)).toList();
        return new GrafoBipartito(a, b);
    }

    private static Personaje evolucionar(Personaje p, Personaje pareja, int nivel) {
        int tope = nivel >= 3 ? 14 : 12;
        int bonoComun = nivel >= 3 ? 2 : 1;
        Map<String, Integer> rasgos = new LinkedHashMap<>(p.caracteristicas());

        for (String c : List.copyOf(rasgos.keySet())) {
            if (pareja.caracteristicas().containsKey(c)) {
                rasgos.put(c, Math.min(tope, rasgos.get(c) + bonoComun));
            }
        }

        Map.Entry<String, Integer> topPareja = pareja.caracteristicas().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (topPareja != null) {
            String claveTop = topPareja.getKey();
            int valTop = topPareja.getValue();
            if (rasgos.containsKey(claveTop)) {
                rasgos.put(claveTop, Math.min(tope, rasgos.get(claveTop) + 1));
            } else if (rasgos.size() < 3) {
                rasgos.put(claveTop, Math.max(6, Math.min(tope, valTop - 2)));
            } else {
                String menor = rasgos.entrySet().stream()
                        .sorted(Comparator
                                .comparing((Map.Entry<String, Integer> e) -> pareja.caracteristicas().containsKey(e.getKey()))
                                .thenComparingInt(Map.Entry::getValue))
                        .map(Map.Entry::getKey)
                        .findFirst()
                        .orElse(null);
                if (menor != null) {
                    rasgos.remove(menor);
                    int nuevoVal = nivel >= 3 ? Math.max(8, Math.min(tope, valTop)) : Math.max(7, Math.min(10, valTop - 1));
                    rasgos.put(claveTop, nuevoVal);
                }
            }
        }

        return new Personaje(p.id(), p.nombre(), p.grupo(), rasgos);
    }
}
