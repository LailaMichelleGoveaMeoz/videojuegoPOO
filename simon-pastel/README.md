# Simón Pastel 🍬

Juego arcade de memoria hecho en **Java Swing**. La jugadora observa una secuencia de colores pastel y debe repetirla en el mismo orden. Cada ronda añade un color nuevo, sube la velocidad y otorga más puntos. El top 10 se guarda en un archivo binario (`scores.dat`) para que los récords sobrevivan entre partidas.

Proyecto de **Programación Orientada a Objetos** construido con arquitectura **MVC**.

![Pantalla del menú](docs/captura-menu.png)

## Vista previa

| Partida | Ranking |
| --- | --- |
| ![Pantalla de juego](docs/captura-juego.png) | ![Tabla de puntajes](docs/captura-ranking.png) |

## Características

- Interfaz gráfica completa y estética pastel, sin recursos externos.
- Cuatro colores: **Rosa**, **Lavanda**, **Menta** y **Mantequilla**.
- Secuencia inicial de 3 colores que crece uno por ronda.
- Puntaje por acierto, bono por ronda, racha y mejor racha.
- Velocidad progresiva: las secuencias se reproducen más rápido en rondas avanzadas.
- Entrada por ratón o teclado (`1–4` y `A/S/D/F`, incluido el teclado numérico).
- Botones bloqueados durante la demostración para evitar clics accidentales.
- Menú principal, pantalla de juego y tabla **Top 10**.
- Guardado del ranking en un archivo binario con serialización Java.
- Manejo seguro de archivos inexistentes, vacíos o dañados.
- Un único temporizador para la demo: se detiene al reiniciar, salir o volver al menú, evitando secuencias superpuestas.

## Inicio rápido

### Windows

Haz doble clic en **`ejecutar.bat`**. El script compila el proyecto y abre el juego automáticamente. Solo necesitas tener instalado un JDK 17 o superior.

### Linux / macOS

```bash
chmod +x ejecutar.sh
./ejecutar.sh
```

Si prefieres compilar manualmente, usa los comandos de la sección [Compilación y ejecución](#compilación-y-ejecución).

## Cómo se juega

1. Pulsa **Jugar** en el menú principal.
2. Observa cómo se iluminan los botones de color, uno a la vez. Durante esta fase los controles están bloqueados.
3. Cuando aparezca el mensaje **“¡Tu turno!”**, repite la secuencia en el mismo orden usando el ratón o las teclas.
4. Si aciertas todos los colores:
   - recibes el bono de ronda,
   - la secuencia crece un color,
   - comienza una nueva demostración, un poco más rápida.
5. Si te equivocas, la partida termina. Se muestran tu puntaje, la ronda alcanzada y tu mejor racha.
6. Si el puntaje entra en el **Top 10**, se pide un nombre y se guarda en `scores.dat`. Después puedes jugar otra vez, ver el ranking o volver al menú.

## Controles

| Acción | Teclas |
| --- | --- |
| Rosa | `1` o `A` (o `1` del teclado numérico) |
| Lavanda | `2` o `S` (o `2` del teclado numérico) |
| Menta | `3` o `D` (o `3` del teclado numérico) |
| Mantequilla | `4` o `F` (o `4` del teclado numérico) |
| Repetir color | Clic sobre el botón |
| Volver al menú | Botón **Menú** |
| Reiniciar partida | Botón **Reiniciar** |

## Puntuación

Cada acierto suma los **puntos base del color multiplicados por la ronda actual**. Al completar una ronda se añade un bono de `40 × ronda`.

| Color | Puntos base |
| --- | ---: |
| Rosa | 10 |
| Lavanda | 12 |
| Menta | 14 |
| Mantequilla | 16 |

Ejemplo: acertar Rosa en la ronda 3 otorga `10 × 3 = 30` puntos. La racha aumenta con cada acierto consecutivo y se reinicia al fallar; la **mejor racha** se conserva y se guarda con el puntaje.

## Persistencia del ranking

- El archivo se llama **`scores.dat`** y se guarda en la carpeta desde la que se ejecuta el juego (idealmente, la raíz del proyecto).
- Se almacena por serialización Java un `ArrayList<ScoreEntry>` con las **10 mejores partidas**.
- Cada entrada contiene nombre, puntos, ronda alcanzada, mejor racha y fecha.
- El ranking se ordena de mayor a menor puntaje. Los empates se resuelven por ronda, luego por mejor racha y finalmente por fecha.
- El archivo **no es texto**: no debe editarse manualmente.
- Para borrar todos los récords, cierra el juego y elimina `scores.dat`. Se volverá a crear al guardar la siguiente partida.

> `scores.dat` se incluye con un ranking vacío para que el repositorio esté listo para ejecutarse.

## Arquitectura MVC

```text
TAREAPOOVIDEOJUEGO/
├── README.md
├── scores.dat
├── .gitignore
├── ejecutar.bat
├── ejecutar.sh
├── docs/
│   ├── captura-menu.png
│   ├── captura-juego.png
│   └── captura-ranking.png
└── src/
    └── com/
        └── simonpastel/
            ├── Main.java
            ├── controller/
            │   └── GameController.java
            ├── model/
            │   ├── ColorPastel.java
            │   ├── SecuenciaJuego.java
            │   ├── ScoreEntry.java
            │   ├── ScoreRepository.java
            │   └── GameModel.java
            └── view/
                ├── PastelTheme.java
                ├── FondoPastel.java
                ├── TarjetaPastel.java
                ├── BotonPastel.java
                ├── BotonRedondeado.java
                ├── MainMenuPanel.java
                ├── GamePanel.java
                ├── ScoreboardPanel.java
                └── MainFrame.java
```

- **Modelo (`model`)**: reglas, estados y puntajes. `GameModel` implementa la máquina de estados `MENU → DEMOSTRANDO → TURNO_JUGADOR → GAME_OVER`; `ScoreRepository` encapsula la lectura/escritura binaria.
- **Vista (`view`)**: componentes Swing, estilos pastel y actualización visual. No contiene reglas del juego.
- **Controlador (`controller`)**: conecta clics y teclas con el modelo, reproduce la secuencia con un `javax.swing.Timer` y coordina los diálogos de fin de partida.
- **`MainFrame`** utiliza `CardLayout` para alternar entre menú, juego y ranking.

## Requisitos

- **JDK 17 o superior**.
- No se necesitan librerías externas ni Maven/Gradle.

Comprobar la versión instalada:

```bash
java -version
javac -version
```

## Compilación y ejecución

> Ejecuta los comandos desde la **raíz del proyecto** (la carpeta que contiene `src` y `README.md`). Así `scores.dat` quedará en el lugar esperado.

### Windows · PowerShell

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $sources
java -cp out com.simonpastel.Main
```

### Windows · Símbolo del sistema (CMD)

```bat
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out com.simonpastel.Main
```

### Linux / macOS

```bash
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out com.simonpastel.Main
```

### Limpiar y recompilar

- PowerShell: `Remove-Item -Recurse -Force out -ErrorAction SilentlyContinue`
- CMD: `rmdir /s /q out`
- Linux/macOS: `rm -rf out`

## Casos borde contemplados

- **Clics o teclas durante la demostración:** se ignoran; el modelo solo acepta entradas en `TURNO_JUGADOR`.
- **Reiniciar a mitad de ronda o durante una demo:** se detiene el temporizador anterior y se apaga cualquier botón iluminado antes de empezar.
- **Volver al menú o abrir el ranking:** se cancela la demo y se bloquean los controles del juego.
- **`scores.dat` inexistente, vacío o corrupto:** el juego no falla; muestra un ranking vacío y puede volver a escribir el archivo.
- **Escritura del ranking:** se escribe primero en un archivo temporal y luego se reemplaza el original para reducir el riesgo de corrupción.
- **Nombre vacío:** no se guarda hasta escribir un nombre válido (máximo 18 caracteres).
- **Secuencias nuevas:** nunca repiten inmediatamente el mismo color para mantener clara la lectura.
- **Temporizador único:** no pueden ejecutarse dos demostraciones a la vez.

## Notas

- El proyecto no usa imágenes ni sonidos externos; toda la estética se dibuja con `Graphics2D` o se define en `PastelTheme`.
- Si el Look and Feel del sistema falla, Swing utiliza el predeterminado automáticamente.
- `scores.dat` debe permanecer junto al directorio de ejecución para conservar los récords. Si ejecutas el juego desde otra carpeta, se creará un archivo nuevo allí.
