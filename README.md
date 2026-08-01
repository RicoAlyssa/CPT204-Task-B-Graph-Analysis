# CPT204 Task B - Graph Analysis

Standalone Java implementation of Task B for the Student Collaboration
Analysis project.

## Included

- An undirected adjacency-list graph
- BFS connectivity and shortest paths for an unweighted graph
- Iterative DFS and connected-component analysis
- The four required Task B query cases
- `student_links.csv`, the supplied collaboration network
- `selected_students.csv`, the 35 students produced by Task A

No Task A sorting implementation or other coursework tasks are included.

## Run

Requires Java 17 or later and PowerShell.

```powershell
& .\scripts\run.ps1
```

## Test

```powershell
& .\scripts\test.ps1
```

The tests cover BFS shortest paths, no-path handling, deterministic iterative
DFS, a 20,000-vertex chain, and all four real-data cases.
