package graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class CollaborationGraph {
    private final Map<String, Set<String>> adjacency = new TreeMap<>();
    private int edgeCount;

    public void addEdge(String student1, String student2) {
        validateId(student1);
        validateId(student2);
        if (student1.equals(student2)) {
            throw new IllegalArgumentException("self-loops are not allowed");
        }

        Set<String> firstNeighbors = adjacency.computeIfAbsent(
                student1,
                ignored -> new TreeSet<>()
        );
        Set<String> secondNeighbors = adjacency.computeIfAbsent(
                student2,
                ignored -> new TreeSet<>()
        );

        if (firstNeighbors.add(student2)) {
            secondNeighbors.add(student1);
            edgeCount++;
        }
    }

    public int getVertexCount() {
        return adjacency.size();
    }

    public int getEdgeCount() {
        return edgeCount;
    }

    public List<String> getNeighbors(String studentId) {
        requireKnownVertex(studentId);
        return Collections.unmodifiableList(
                new ArrayList<>(adjacency.get(studentId))
        );
    }

    public List<String> breadthFirstTraversal(String start) {
        requireKnownVertex(start);

        Set<String> visited = new LinkedHashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        visited.add(start);
        queue.addLast(start);

        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            for (String neighbor : adjacency.get(current)) {
                if (visited.add(neighbor)) {
                    queue.addLast(neighbor);
                }
            }
        }

        return Collections.unmodifiableList(new ArrayList<>(visited));
    }

    public List<String> depthFirstTraversal(String start) {
        requireKnownVertex(start);
        Set<String> visited = new LinkedHashSet<>();
        depthFirstSearch(start, visited);
        return Collections.unmodifiableList(new ArrayList<>(visited));
    }

    public PathResult shortestPath(String start, String destination) {
        validateId(start);
        validateId(destination);
        if (!adjacency.containsKey(start)) {
            return PathResult.failure(
                    start,
                    destination,
                    PathStatus.START_NOT_FOUND
            );
        }
        if (!adjacency.containsKey(destination)) {
            return PathResult.failure(
                    start,
                    destination,
                    PathStatus.DESTINATION_NOT_FOUND
            );
        }
        if (start.equals(destination)) {
            return PathResult.found(start, destination, List.of(start));
        }

        Set<String> visited = new LinkedHashSet<>();
        Map<String, String> parent = new HashMap<>();
        Deque<String> queue = new ArrayDeque<>();
        visited.add(start);
        queue.addLast(start);

        while (!queue.isEmpty() && !visited.contains(destination)) {
            String current = queue.removeFirst();
            for (String neighbor : adjacency.get(current)) {
                if (visited.add(neighbor)) {
                    parent.put(neighbor, current);
                    queue.addLast(neighbor);
                }
            }
        }

        if (!visited.contains(destination)) {
            return PathResult.failure(
                    start,
                    destination,
                    PathStatus.NO_PATH
            );
        }

        LinkedList<String> path = new LinkedList<>();
        String current = destination;
        while (current != null) {
            path.addFirst(current);
            if (current.equals(start)) {
                break;
            }
            current = parent.get(current);
        }
        return PathResult.found(start, destination, path);
    }

    public boolean isConnected(String start, String destination) {
        return shortestPath(start, destination).getStatus() == PathStatus.FOUND;
    }

    public Set<String> connectedComponent(String start) {
        requireKnownVertex(start);
        Set<String> component = new LinkedHashSet<>();
        depthFirstSearch(start, component);
        return Collections.unmodifiableSet(component);
    }

    public List<Set<String>> connectedComponents() {
        Set<String> visited = new LinkedHashSet<>();
        List<Set<String>> components = new ArrayList<>();

        for (String vertex : adjacency.keySet()) {
            if (!visited.contains(vertex)) {
                Set<String> component = new LinkedHashSet<>();
                depthFirstSearch(vertex, component);
                visited.addAll(component);
                components.add(Collections.unmodifiableSet(component));
            }
        }

        return Collections.unmodifiableList(components);
    }

    public boolean containsVertex(String studentId) {
        validateId(studentId);
        return adjacency.containsKey(studentId);
    }

    private void depthFirstSearch(
            String start,
            Set<String> visited
    ) {
        if (!visited.add(start)) {
            return;
        }

        Deque<Iterator<String>> stack = new ArrayDeque<>();
        stack.push(adjacency.get(start).iterator());

        while (!stack.isEmpty()) {
            Iterator<String> neighbors = stack.peek();
            if (!neighbors.hasNext()) {
                stack.pop();
                continue;
            }

            String neighbor = neighbors.next();
            if (visited.add(neighbor)) {
                stack.push(adjacency.get(neighbor).iterator());
            }
        }
    }

    private void requireKnownVertex(String studentId) {
        validateId(studentId);
        if (!adjacency.containsKey(studentId)) {
            throw new IllegalArgumentException(
                    "student ID is not present in the graph: " + studentId
            );
        }
    }

    private void validateId(String studentId) {
        Objects.requireNonNull(studentId, "studentId");
        if (studentId.isBlank()) {
            throw new IllegalArgumentException(
                    "student ID must not be blank"
            );
        }
    }
}
