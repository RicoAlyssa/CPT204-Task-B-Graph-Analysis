package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import graph.PathResult;

public final class TaskBResult {
    private final int totalSelectedStudents;
    private final PathResult case1Path;
    private final PathResult case2Path;
    private final List<String> case3SelectedStudents;
    private final List<SelectedComponentGroup> componentGroups;
    private final List<String> absentSelectedStudents;
    private final int selectedStudentsFoundInGraph;
    private final double largestComponentShare;
    private final String distributionConclusion;

    public TaskBResult(
            int totalSelectedStudents,
            PathResult case1Path,
            PathResult case2Path,
            List<String> case3SelectedStudents,
            List<SelectedComponentGroup> componentGroups,
            List<String> absentSelectedStudents,
            int selectedStudentsFoundInGraph,
            double largestComponentShare,
            String distributionConclusion
    ) {
        this.totalSelectedStudents = totalSelectedStudents;
        this.case1Path = Objects.requireNonNull(case1Path, "case1Path");
        this.case2Path = Objects.requireNonNull(case2Path, "case2Path");
        this.case3SelectedStudents = immutableCopy(case3SelectedStudents);
        this.componentGroups = immutableCopy(componentGroups);
        this.absentSelectedStudents = immutableCopy(absentSelectedStudents);
        this.selectedStudentsFoundInGraph = selectedStudentsFoundInGraph;
        this.largestComponentShare = largestComponentShare;
        this.distributionConclusion = Objects.requireNonNull(
                distributionConclusion,
                "distributionConclusion"
        );
    }

    public int getTotalSelectedStudents() {
        return totalSelectedStudents;
    }

    public PathResult getCase1Path() {
        return case1Path;
    }

    public PathResult getCase2Path() {
        return case2Path;
    }

    public List<String> getCase3SelectedStudents() {
        return case3SelectedStudents;
    }

    public List<SelectedComponentGroup> getComponentGroups() {
        return componentGroups;
    }

    public List<String> getAbsentSelectedStudents() {
        return absentSelectedStudents;
    }

    public int getSelectedStudentsFoundInGraph() {
        return selectedStudentsFoundInGraph;
    }

    public double getLargestComponentShare() {
        return largestComponentShare;
    }

    public String getDistributionConclusion() {
        return distributionConclusion;
    }

    private static <T> List<T> immutableCopy(List<T> source) {
        Objects.requireNonNull(source, "source");
        return Collections.unmodifiableList(new ArrayList<>(source));
    }
}
