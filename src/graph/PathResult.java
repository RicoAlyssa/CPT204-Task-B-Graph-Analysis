package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class PathResult {
    private final String start;
    private final String destination;
    private final PathStatus status;
    private final List<String> path;

    private PathResult(
            String start,
            String destination,
            PathStatus status,
            List<String> path
    ) {
        this.start = start;
        this.destination = destination;
        this.status = Objects.requireNonNull(status, "status");
        this.path = Collections.unmodifiableList(new ArrayList<>(path));
    }

    public static PathResult found(
            String start,
            String destination,
            List<String> path
    ) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException(
                    "a found path must contain at least one vertex"
            );
        }
        return new PathResult(start, destination, PathStatus.FOUND, path);
    }

    public static PathResult failure(
            String start,
            String destination,
            PathStatus status
    ) {
        if (status == PathStatus.FOUND) {
            throw new IllegalArgumentException(
                    "failure status must not be FOUND"
            );
        }
        return new PathResult(start, destination, status, List.of());
    }

    public String getStart() {
        return start;
    }

    public String getDestination() {
        return destination;
    }

    public PathStatus getStatus() {
        return status;
    }

    public List<String> getPath() {
        return path;
    }

    public int getEdgeLength() {
        if (status != PathStatus.FOUND) {
            return -1;
        }
        return path.size() - 1;
    }
}
