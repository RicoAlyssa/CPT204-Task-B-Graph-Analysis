package app;

import java.util.List;
import java.util.Locale;

import graph.CollaborationGraph;
import graph.PathResult;
import graph.PathStatus;
import service.SelectedComponentGroup;
import service.TaskBResult;

public final class ConsoleReportWriter {
    public String render(
            int inputLinkCount,
            CollaborationGraph graph,
            TaskBResult result
    ) {
        StringBuilder output = new StringBuilder();
        output.append("TASK B - GRAPH ALGORITHM EVALUATION\n");
        output.append("===================================\n");
        output.append("Graph representation: undirected adjacency list\n");
        output.append("Traversal/search: BFS shortest path; iterative DFS components\n");
        output.append("Input edges: ").append(inputLinkCount)
                .append("; unique graph edges: ").append(graph.getEdgeCount())
                .append("; vertices: ").append(graph.getVertexCount())
                .append("; connected components: ")
                .append(graph.connectedComponents().size())
                .append("\n\n");

        appendPathCase(output, "Case 1 - Highest A to highest B", result.getCase1Path());
        appendPathCase(output, "Case 2 - Highest A to lowest selected A", result.getCase2Path());

        output.append("Case 3 - Selected students in the same component as ")
                .append(result.getCase1Path().getStart()).append('\n');
        output.append("Selected students in component (")
                .append(result.getCase3SelectedStudents().size())
                .append("): ")
                .append(String.join(", ", result.getCase3SelectedStudents()))
                .append("\n\n");

        output.append("Case 4 - Distribution of all 35 selected students\n");
        output.append("Selected students found in graph: ")
                .append(result.getSelectedStudentsFoundInGraph()).append("/")
                .append(result.getTotalSelectedStudents()).append('\n');
        output.append("Selected students absent from graph: ")
                .append(result.getAbsentSelectedStudents().isEmpty()
                        ? "none"
                        : String.join(", ", result.getAbsentSelectedStudents()))
                .append('\n');
        output.append("Represented connected components: ")
                .append(result.getComponentGroups().size()).append('\n');
        for (SelectedComponentGroup group : result.getComponentGroups()) {
            output.append("  Component ").append(group.getComponentNumber())
                    .append(" (representative ").append(group.getRepresentativeId())
                    .append(", total graph vertices ").append(group.getTotalVertexCount())
                    .append(", selected ").append(group.getSelectedStudentCount())
                    .append("): ")
                    .append(String.join(", ", group.getSelectedStudentIds()))
                    .append('\n');
        }
        output.append(String.format(
                Locale.ROOT,
                "Largest represented component share: %.2f%%%n",
                result.getLargestComponentShare() * 100.0
        ));
        output.append("Conclusion: ").append(result.getDistributionConclusion())
                .append('\n');
        return output.toString();
    }

    private void appendPathCase(
            StringBuilder output,
            String title,
            PathResult path
    ) {
        output.append(title).append('\n');
        output.append("Start: ").append(path.getStart()).append('\n');
        output.append("Destination: ").append(path.getDestination()).append('\n');
        output.append("Status: ").append(path.getStatus()).append('\n');
        output.append("Connected: ")
                .append(path.getStatus() == PathStatus.FOUND ? "Yes" : "No")
                .append('\n');
        if (path.getStatus() == PathStatus.FOUND) {
            output.append("Path: ").append(String.join(" -> ", path.getPath()))
                    .append('\n');
            output.append("Path length (edges): ").append(path.getEdgeLength())
                    .append('\n');
        } else {
            output.append("Path: none\nPath length (edges): not applicable\n");
        }
        output.append('\n');
    }
}
