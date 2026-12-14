package com.lovecharm.backend;

import java.util.*;

/**
 * Fábrica de niveles.
 * Nivel 1: datos base del prototipo.
 * Niveles 2 y 3: continuación narrativa y estructural a partir de las parejas elegidas en el nivel anterior.
 */
public final class NivelFactory {
    private static final String[] RASGOS_AGORA = {"Armonía", "Filosofía", "Teatro", "Astronomía", "Poesía"};
    private static final String[] RASGOS_OLIMPO = {"Destino", "Eternidad", "Sabiduría", "Pasión", "Gloria"};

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
     * Genera el Nivel 2 (La Prueba del Ágora) o el Nivel 3 (El Banquete del Olimpo)
     * continuando la historia de las parejas formadas en el nivel previo.
     */
    public static GrafoBipartito siguienteNivel(int nivel, GrafoBipartito anterior, List<Par> paresElegidos) {
        Map<String, Personaje> mapaA = new HashMap<>(), mapaB = new HashMap<>();
        anterior.grupoA().forEach(p -> mapaA.put(p.id(), p));
        anterior.grupoB().forEach(p -> mapaB.put(p.id(), p));

        Map<String, Personaje> nuevosA = new HashMap<>(), nuevosB = new HashMap<>();
        int idx = 0;
        for (Par par : paresElegidos) {
            Personaje pa = mapaA.get(par.idA());
            Personaje pb = mapaB.get(par.idB());
            if (pa != null && pb != null) {
                boolean afin = par.compatibilidad() >= (nivel == 2 ? 75.0 : 80.0);
                nuevosA.put(pa.id(), continuarHistoria(pa, pb, nivel, afin, idx));
                nuevosB.put(pb.id(), continuarHistoria(pb, pa, nivel, afin, idx + 1));
                idx++;
            }
        }

        List<Personaje> a = anterior.grupoA().stream().map(p -> nuevosA.getOrDefault(p.id(), p)).toList();
        List<Personaje> bRaw = anterior.grupoB().stream().map(p -> nuevosB.getOrDefault(p.id(), p)).toList();

        // Rotar el orden visual de B en cada capítulo para que la disposición cambie junto con la historia.
        List<Personaje> b = new ArrayList<>(bRaw.size());
        int shift = nivel == 2 ? 2 : 1;
        for (int i = 0; i < bRaw.size(); i++) b.add(bRaw.get((i + shift) % bRaw.size()));

        return new GrafoBipartito(a, b);
    }

    private static Personaje continuarHistoria(Personaje p, Personaje pareja, int nivel, boolean afin, int seed) {
        int tope = nivel >= 3 ? 14 : 12;
        Map<String, Integer> rasgos = new LinkedHashMap<>(p.caracteristicas());
        String[] catalogo = nivel == 2 ? RASGOS_AGORA : RASGOS_OLIMPO;

        if (afin) {
            // La pareja funcionó: sus rasgos en común crecen y suman un vínculo del nuevo capítulo.
            for (String c : List.copyOf(rasgos.keySet())) {
                if (pareja.caracteristicas().containsKey(c)) {
                    rasgos.put(c, Math.min(tope, rasgos.get(c) + 2));
                }
            }
            String vinculo = catalogo[0];
            if (!rasgos.containsKey(vinculo)) {
                insertarOReemplazarMenor(rasgos, vinculo, nivel == 2 ? 9 : 11, pareja);
            }
        } else {
            // Cita con poca química: conservan huella de su ex-pareja pero buscan nuevos horizontes.
            String nuevoInteres = catalogo[1 + Math.floorMod(seed, catalogo.length - 1)];
            insertarOReemplazarMenor(rasgos, nuevoInteres, nivel == 2 ? 8 : 10, pareja);

            pareja.caracteristicas().entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .ifPresent(top -> {
                        if (rasgos.containsKey(top.getKey())) {
                            rasgos.put(top.getKey(), Math.min(tope, rasgos.get(top.getKey()) + 1));
                        } else {
                            insertarOReemplazarMenor(rasgos, top.getKey(), Math.max(7, Math.min(10, top.getValue() - 1)), pareja);
                        }
                    });
        }

        return new Personaje(p.id(), p.nombre(), p.grupo(), rasgos);
    }

    private static void insertarOReemplazarMenor(Map<String, Integer> rasgos, String clave, int valor, Personaje pareja) {
        if (rasgos.size() < 3) {
            rasgos.put(clave, valor);
            return;
        }
        String menor = rasgos.entrySet().stream()
                .sorted(Comparator
                        .comparing((Map.Entry<String, Integer> e) -> pareja.caracteristicas().containsKey(e.getKey()))
                        .thenComparingInt(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        if (menor != null) {
            rasgos.remove(menor);
            rasgos.put(clave, valor);
        }
    }
}
