# LoveCharm — Cupido en la Hélade (Java)

Juego basado en el grafo bipartito ponderado G = (A ∪ B, E, w) del informe.

## Estructura
- `backend/` (lógica pura, sin Swing)
  - `Personaje` — vértice x, potencial y(x)
  - `DisjointSet` — Union-Find: valida que M sea emparejamiento perfecto (todos los conjuntos de tamaño 2)
  - `GrafoBipartito` — A ∩ B = ∅, pesos w, cota Σy(x), óptimo M* (algoritmo húngaro, escala a cualquier n)
  - `NivelFactory` — nivel 1 (mismos datos del prototipo Python)
  - `GameService` — fachada: única puerta de entrada del frontend
- `frontend/` (Swing, tema griego + Cupido): `LoveCharmApp`, `BoardPanel`, `GreekTheme`

## Ejecutar (JDK 17+)
    Windows: build.bat   |   Linux/macOS: ./build.sh

Recursos (PNG y fuente Press Start 2P, licencia OFL) en resources/, cargados por AssetLoader desde el classpath. Frontend: LoveCharmApp (CardLayout), MenuPanel, BoardPanel, ResultsOverlay, PixelButton, GreekTheme.

## Jugar
Clic en un personaje de A y luego en su pareja de B. Al pasar el mouse sobre B se muestra el peso
previsto y los rasgos en común (♥). Al completar 5 parejas se habilita FINALIZAR y aparece el veredicto: W(M) ≤ W(M*) ≤ Σy(x).
