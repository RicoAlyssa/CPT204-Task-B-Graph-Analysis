package app;

import java.nio.file.Path;
import java.util.List;

import graph.CollaborationGraph;
import io.CsvDataException;
import io.LinkCsvReader;
import io.SelectedStudentCsvReader;
import model.SelectedStudent;
import model.StudentLink;
import service.GraphAnalysisService;
import service.TaskBResult;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        Path dataDirectory = args.length == 0 ? Path.of("data") : Path.of(args[0]);
        try {
            List<SelectedStudent> selected = new SelectedStudentCsvReader().read(
                    dataDirectory.resolve("selected_students.csv")
            );
            List<StudentLink> links = new LinkCsvReader().read(
                    dataDirectory.resolve("student_links.csv")
            );
            CollaborationGraph graph = new CollaborationGraph();
            for (StudentLink link : links) {
                graph.addEdge(link.getStudent1(), link.getStudent2());
            }
            TaskBResult result = new GraphAnalysisService().analyze(selected, graph);
            System.out.print(new ConsoleReportWriter().render(
                    links.size(),
                    graph,
                    result
            ));
        } catch (CsvDataException | IllegalArgumentException exception) {
            System.err.println("Application failed: " + exception.getMessage());
            System.exit(1);
        }
    }
}
