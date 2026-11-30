# Where Is My Cat? 🐾

*A Little Adventure in Data Structures & Algorithms*

A little cat. A big house. Three algorithms.

A dependency-free, offline Java Swing game: arrive home, explore a cozy house, and find your missing cat with BFS, DFS, or Dijkstra. All art is drawn locally with Graphics2D.

![The house before the search](preview.png)

![Animated orange cat: blinking, breathing, tail swishing, and grooming](cat-preview.gif)

## Run

Install a **JDK 21 or newer** (not just a JRE).

macOS / Linux:

```sh
./run.sh
```

Windows: run `run.bat`, or compile in your IDE and run `cat.Game`.

Build a portable JAR:

```sh
./build.sh
java -jar build/where-is-my-cat.jar
```

The JAR requires Java 21+. No Maven, Gradle, downloads, database, APIs, or network connection are needed.

## Play and present

1. A cat is randomly hidden at one of 12 reachable inspection spots. Its position stays secret.
2. Select BFS and press **Start searching**. Pause/resume, change speed, or use **One step** to inspect one vertex.
3. The owner walks along legal grid edges between search expansions. Mint cells represent expanded vertices; walking through a cell does not itself inspect it.
4. When the cat is found, the final predecessor path appears and a cluster of pixel hearts rises, drifts, and fades above the reunited pair. A gently pulsing heart stays with the cat until replay.
5. Select DFS or Dijkstra, or press **Replay same cat**, to repeat without changing the target. Completed results remain in the comparison table.
6. After discovery, **Find cheapest route** demonstrates Dijkstra navigation from the entrance to the now-known cat.
7. **Hide somewhere new** changes the cat position and clears comparisons.

Six furnished rooms surround a central hallway: living room, bedroom, garage, kitchen, bathroom, and reading room. The garage has a car, roller shutter, workbench, and toolbox. Other rooms include sofa cushions, a TV, a tea table, a quilted bed, nightstand, kitchen appliances and place settings, a bathtub with a rubber duck, towels, bookshelves, lamps, and potted plants. Windows, curtains, framed pictures, and a hallway clock decorate the walls. All floor-standing furniture blocks its grid footprint; wall details stay on wall cells. Kitchen and bathroom tiles are normal-cost floor; the blue wet patch remains cost 5. The graph uses four-way adjacency, impassable walls/furniture, and destination-entry costs: floor 1, carpet 2, clutter 3, wet floor 5. The entrance has zero initial cost. Question marks represent accessible inspection positions beside furniture, rather than blocked furniture cells.

## Algorithms and data structures

| Algorithm | Frontier | Guarantee | Time |
|---|---|---|---|
| BFS | FIFO queue (`ArrayDeque`) | Minimum number of edges | O(V + E) |
| DFS | LIFO stack (`ArrayDeque`) | A reachable traversal path | O(V + E) |
| Dijkstra | Manually implemented stable binary min-heap | Minimum total entry cost | O((V + E) log V) on this bounded-degree grid |

`HashMap` stores distances and predecessors. `HashSet` prevents repeated expansion. BFS/DFS mark vertices on insertion; Dijkstra settles on minimum-priority removal, relaxes distances, and discards stale heap entries. Ties are deterministic. Search mode never uses the hidden target to guide exploration: it only checks equality at inspection. The heap panel shows the actual heap array, **not a sorted list**; stale entries can remain until removed.

Statistics include visited vertices, inspected hiding spots, final path moves, final path cost, and computation time. The final path is the entrance-to-cat predecessor path, not the owner's accumulated animation travel. Compute + trace time uses `System.nanoTime()` around search and trace generation; Swing delays, drawing, and the owner's inter-inspection travel are excluded. It is an instrumented teaching measurement, not a warmed-up algorithm benchmark. Memory includes retained frontier snapshots for replay, in addition to the algorithms' usual working storage.

## Source map

- `src/cat/House.java`: immutable weighted grid, furniture, hiding positions.
- `src/cat/Search.java`: manually implemented BFS, DFS, Dijkstra; immutable replay events.
- `src/cat/MinHeap.java`: generic stable binary heap with lazy distance updates.
- `src/cat/Game.java`: Swing controls, timer animation, map layers, comparisons.
- `src/cat/CatSprite.java`: full-body orange pixel cat with short ears, paws, a swishing tail, breathing, blinking, and occasional paw grooming. Animation begins after discovery and resets on replay.
- `src/cat/RoomArt.java`: detailed pixel furniture, windows, curtains, wall art, and room decorations.
- `test/cat/SearchTest.java`: independent Bellman-Ford oracle, all hiding spots, reachability, legal paths, weighted differences, heap ordering, repeatability, unreachable goals.
- `test/cat/GameTest.java`: EDT integration for search controls, step, pause/resume, discovery, replay, navigation, scenario reset.

## Verify

```sh
./test.sh
java -Djava.awt.headless=true -jar build/where-is-my-cat.jar --render build/preview.png
java -Djava.awt.headless=true -jar build/where-is-my-cat.jar --render build/found.png found
```

GitHub Actions builds with Java 21, executes both suites, renders the UI headlessly, and uploads the runnable JAR and preview. Local development was validated with JDK 24 targeting Java 21.

## Current scope

This first playable version includes hand-drawn furniture, an animated owner, discovery hearts, live frontier snapshots, same-scenario comparison, and known-target navigation. A map editor and distributable native installers remain optional future work. A self-contained macOS app image is supported with `package-macos.sh`. The UI is in English for classroom demonstrations.

## Sound: Little Paws

The original **Little Paws** soundtrack is AI-composed in code and synthesized locally: an eight-bar 104 BPM chip tune with pulse-wave melody and arpeggios, triangle bass, and soft noise percussion. The music signal is quantized to 8-bit levels, then mixed into a 16-bit PCM output stream. No third-party recordings, cloud music service, runtime downloads, or audio libraries are used.

Each inspected vertex plays a short, gently varying note, including in step mode. Discovery plays a rising four-note jingle, a synthesized “meow,” and a breathing purr loop. Cat vocals are stylized synthesis, not recordings of a real cat. Music automatically becomes quieter after discovery. Replaying, changing algorithm, or hiding a new cat stops the discovery sounds. The footer provides separate **Music** and **SFX** toggles plus a master volume slider, initially at 50%.

A daemon mixer handles synthesis and Java Sound output away from the Swing event thread. Headless rendering and automated tests do not open audio hardware. If the audio device cannot be opened, the footer reports **Audio unavailable** and the game remains playable. Close the game window to release the audio device.

Export the soundtrack, effects, and listening preview as WAV files for listening or editing:

```sh
./build.sh
java -cp build/classes cat.Soundtrack build/audio
```

`SoundtrackTest` verifies waveform bounds, audible signal, 8-bit quantization, soft loop boundaries, deterministic synthesis and WAV metadata. UI integration tests cover sound triggers, separate toggles, volume, and cancellation on replay. Automated waveform tests verify the signals, not subjective sound quality or the user's speaker volume.

AI assistance: OpenAI Codex assisted with project design, implementation, tests, pixel art, and original procedural music/sound synthesis. The student should review and understand the implementation and disclose AI assistance in submitted course materials as required by the CPS350 syllabus.

## App icon and macOS app

The Finder/Dock icon uses the same full-body cat drawing as the game, set on a warm cream rounded tile. `AppIcon` also applies it to the Swing window and supported desktop taskbars. The icon is drawn at native resolutions from 16 through 1024 pixels, including Retina variants.

Build a self-contained macOS app with a JDK that includes `jpackage`:

```sh
./package-macos.sh
```

This creates `build/macos/Where Is My Cat.app` and `Where Is My Cat-macOS.zip`, including a minimal Java runtime. Double-click the app to launch; no separate Java installation is needed. Packaging runs in a temporary local directory to avoid synced-folder Finder metadata interfering with ad-hoc signing, and archives the verified bundle before copying it to the destination. Native builds are for the build machine's OS/architecture, with a local ad-hoc signature rather than Apple notarization.

Regenerate the icon assets after changing the cat design:

```sh
./build.sh
java -Djava.awt.headless=true -cp build/classes cat.AppIcon assets
```
