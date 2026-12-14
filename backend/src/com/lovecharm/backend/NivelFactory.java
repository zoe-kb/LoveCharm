package com.lovecharm.backend;

import java.util.*;

/**
 * Fábrica de niveles.
 * Nivel 1: personajes base del prototipo.
 * Niveles 2 y 3: nuevos personajes enviados por las parejas formadas en el nivel anterior,
 * heredando sus afinidades y el resultado de su compatibilidad.
 */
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
     * Genera el Nivel 2 (nuevos personajes del Ágora) o Nivel 3 (nuevos invitados del Olimpo)
     * con continuidad narrativa respecto a las parejas elegidas en el nivel previo.
     */
    public static GrafoBipartito siguienteNivel(int nivel, GrafoBipartito anterior, List<Par> paresElegidos) {
        Map<String, Personaje> mapaA = new HashMap<>(), mapaB = new HashMap<>();
        anterior.grupoA().forEach(p -> mapaA.put(p.id(), p));
        anterior.grupoB().forEach(p -> mapaB.put(p.id(), p));

        List<Personaje> baseA = nivel == 2 ? baseNivelDosA() : baseNivelTresA();
        List<Personaje> baseB = nivel == 2 ? baseNivelDosB() : baseNivelTresB();

        List<Personaje> a = new ArrayList<>(baseA.size());
        List<Personaje> b = new ArrayList<>(baseB.size());

        for (int i = 0; i < baseA.size(); i++) {
            Par par = i < paresElegidos.size() ? paresElegidos.get(i) : null;
            Personaje pa = par == null ? null : mapaA.get(par.idA());
            Personaje pb = par == null ? null : mapaB.get(par.idB());
            a.add(heredar(baseA.get(i), pa, pb, par, nivel));
        }

        int shift = nivel == 2 ? 2 : 1;
        for (int j = 0; j < baseB.size(); j++) {
            int srcIdx = (j + shift) % Math.max(1, paresElegidos.size());
            Par par = srcIdx < paresElegidos.size() ? paresElegidos.get(srcIdx) : null;
            Personaje pa = par == null ? null : mapaA.get(par.idA());
            Personaje pb = par == null ? null : mapaB.get(par.idB());
            b.add(heredar(baseB.get(j), pb, pa, par, nivel));
        }

        return new GrafoBipartito(a, b);
    }

    private static List<Personaje> baseNivelDosA() {
        return List.of(
            new Personaje("A1", "Selene", "A", r("Astronomía", 9, "Música", 8)),
            new Personaje("A2", "León",   "A", r("Deporte", 9, "Aventura", 8)),
            new Personaje("A3", "Clío",   "A", r("Lectura", 9, "Teatro", 8)),
            new Personaje("A4", "Mateo",  "A", r("Filosofía", 9, "Calma", 8)),
            new Personaje("A5", "Nora",   "A", r("Arte", 9, "Empatía", 8)));
    }

    private static List<Personaje> baseNivelDosB() {
        return List.of(
            new Personaje("B1", "Apolo",  "B", r("Música", 10, "Poesía", 8)),
            new Personaje("B2", "Atenea", "B", r("Ciencia", 10, "Filosofía", 9)),
            new Personaje("B3", "Hermes", "B", r("Viajes", 10, "Aventura", 8)),
            new Personaje("B4", "Dafne",  "B", r("Calma", 9, "Té", 8)),
            new Personaje("B5", "Orfeo",  "B", r("Teatro", 9, "Empatía", 9)));
    }

    private static List<Personaje> baseNivelTresA() {
        return List.of(
            new Personaje("A1", "Talía",    "A", r("Teatro", 10, "Humor", 9)),
            new Personaje("A2", "Teseo",    "A", r("Aventura", 10, "Deporte", 8)),
            new Personaje("A3", "Calíope",  "A", r("Poesía", 10, "Música", 9)),
            new Personaje("A4", "Perseo",   "A", r("Gloria", 9, "Ciencia", 8)),
            new Personaje("A5", "Casandra", "A", r("Astronomía", 10, "Empatía", 8)));
    }

    private static List<Personaje> baseNivelTresB() {
        return List.of(
            new Personaje("B1", "Eros",     "B", r("Pasión", 10, "Empatía", 9)),
            new Personaje("B2", "Psique",   "B", r("Armonía", 10, "Arte", 8)),
            new Personaje("B3", "Aquiles",  "B", r("Gloria", 10, "Aventura", 9)),
            new Personaje("B4", "Penélope", "B", r("Sabiduría", 10, "Calma", 9)),
            new Personaje("B5", "Ulises",   "B", r("Viajes", 10, "Filosofía", 9)));
    }

    private static Personaje heredar(Personaje nuevo, Personaje mentor, Personaje parejaMentor, Par par, int nivel) {
        if (mentor == null || parejaMentor == null || par == null) return nuevo;
        int tope = nivel >= 3 ? 13 : 11;
        boolean afin = par.compatibilidad() >= (nivel == 2 ? 75.0 : 80.0);
        Map<String, Integer> rasgos = new LinkedHashMap<>(nuevo.caracteristicas());

        // Rasgo heredado: el mejor rasgo en común de la pareja mentora, o el principal del mentor.
        String legado = mentor.caracteristicas().entrySet().stream()
                .filter(e -> parejaMentor.caracteristicas().containsKey(e.getKey()))
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElseGet(() -> mentor.caracteristicas().entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse("Armonía"));

        int val = afin ? (nivel == 2 ? 9 : 11) : (nivel == 2 ? 7 : 8);
        if (rasgos.containsKey(legado)) {
            rasgos.put(legado, Math.min(tope, rasgos.get(legado) + (afin ? 2 : 1)));
            String extra = nivel == 2 ? "Armonía" : "Destino";
            if (!rasgos.containsKey(extra) && rasgos.size() < 3) {
                rasgos.put(extra, afin ? 9 : 7);
            }
        } else if (rasgos.size() < 3) {
            rasgos.put(legado, val);
        }

        return new Personaje(nuevo.id(), nuevo.nombre(), nuevo.grupo(), rasgos);
    }
}
