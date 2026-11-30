# Where Is My Cat? 🐾

*A Little Adventure in Data Structures & Algorithms*

A little cat. A big house. Three algorithms.

A dependency-free, offline Java Swing game: arrive home, explore a cozy house, and find your missing cat with BFS, DFS, or Dijkstra. All art is drawn locally with Graphics2D.

![The house before the search](preview.png)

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
4. When the cat is found, the final predecessor path and discovery hearts appear.
5. Select DFS or Dijkstra, or press **Replay same cat**, to repeat without changing the target. Completed results remain in the comparison table.
6. After discovery, **Find cheapest route** demonstrates Dijkstra navigation from the entrance to the now-known cat.
7. **Hide somewhere new** changes the cat position and clears comparisons.

Six furnished rooms surround a central hallway. The graph uses four-way adjacency, impassable walls/furniture, and destination-entry costs: floor 1, carpet 2, clutter 3, wet floor 5. The entrance has zero initial cost. Question marks represent accessible inspection positions beside furniture, rather than blocked furniture cells.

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
- `src/cat/Game.java`: Swing controls, timer animation, Graphics2D pixel art, comparisons.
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

This first playable version includes hand-drawn furniture, an animated owner, discovery hearts, live frontier snapshots, same-scenario comparison, and known-target navigation. Sound/music, a map editor, and packaged native installers remain optional future work. The UI is in English for classroom demonstrations.
