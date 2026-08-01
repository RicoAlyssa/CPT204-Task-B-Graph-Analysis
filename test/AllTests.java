package test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import graph.CollaborationGraph;
import graph.PathResult;
import graph.PathStatus;
import io.CsvDataException;
import io.LinkCsvReader;
import io.SelectedStudentCsvReader;
import model.SelectedStudent;
import model.StudentLink;
import service.GraphAnalysisService;
import service.TaskBResult;

public final class AllTests {
    private AllTests() {
    }

    public static void main(String[] args) throws Exception {
        testShortestPathAndNoPath();
        testDeepIterativeDfs();
        testRealDataCases();
        System.out.println("ALL TASK B TESTS PASSED");
    }

    private static void testShortestPathAndNoPath() {
        CollaborationGraph graph = new CollaborationGraph();
        graph.addEdge("A", "B");
        graph.addEdge("A", "C");
        graph.addEdge("B", "D");
        graph.addEdge("C", "D");
        graph.addEdge("X", "Y");

        PathResult path = graph.shortestPath("A", "D");
        assertEquals(PathStatus.FOUND, path.getStatus(), "path status");
        assertEquals(List.of("A", "B", "D"), path.getPath(), "shortest path");
        assertEquals(2, path.getEdgeLength(), "path length");
        assertEquals(
                PathStatus.NO_PATH,
                graph.shortestPath("A", "X").getStatus(),
                "no-path status"
        );
        assertEquals(
                List.of("A", "B", "D", "C"),
                graph.depthFirstTraversal("A"),
                "deterministic DFS"
        );
    }

    private static void testDeepIterativeDfs() {
        final int vertexCount = 20_000;
        CollaborationGraph graph = new CollaborationGraph();
        for (int index = 1; index < vertexCount; index++) {
            graph.addEdge(vertexId(index - 1), vertexId(index));
        }
        List<String> traversal = graph.depthFirstTraversal(vertexId(0));
        assertEquals(vertexCount, traversal.size(), "deep traversal size");
        assertEquals(
                vertexId(vertexCount - 1),
                traversal.get(vertexCount - 1),
                "deep traversal last vertex"
        );
    }

    private static void testRealDataCases() throws CsvDataException {
        Path data = Path.of("data");
        List<SelectedStudent> selected = new SelectedStudentCsvReader().read(
                data.resolve("selected_students.csv")
        );
        List<StudentLink> links = new LinkCsvReader().read(
                data.resolve("student_links.csv")
        );
        CollaborationGraph graph = new CollaborationGraph();
        for (StudentLink link : links) {
            graph.addEdge(link.getStudent1(), link.getStudent2());
        }
        TaskBResult result = new GraphAnalysisService().analyze(selected, graph);

        assertEquals(
                List.of("A0001", "A0200", "B0001"),
                result.getCase1Path().getPath(),
                "Case 1"
        );
        assertEquals(2, result.getCase1Path().getEdgeLength(), "Case 1 length");
        assertEquals(
                List.of("A0001", "A0300", "A0008"),
                result.getCase2Path().getPath(),
                "Case 2"
        );
        assertEquals(2, result.getCase2Path().getEdgeLength(), "Case 2 length");
        assertEquals(18, result.getCase3SelectedStudents().size(), "Case 3 count");

        List<Integer> distribution = new ArrayList<>();
        result.getComponentGroups().forEach(
                group -> distribution.add(group.getSelectedStudentCount())
        );
        assertEquals(List.of(18, 10, 5, 2), distribution, "Case 4 distribution");
        assertEquals(0, result.getAbsentSelectedStudents().size(), "absent selected");
    }

    private static String vertexId(int index) {
        return String.format("N%05d", index);
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(
                    label + ": expected " + expected + " but received " + actual
            );
        }
    }
}
