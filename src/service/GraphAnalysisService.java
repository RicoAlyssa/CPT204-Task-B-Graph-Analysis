package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graph.CollaborationGraph;
import graph.PathResult;
import model.Community;
import model.SelectedStudent;

public final class GraphAnalysisService {
    private static final int REQUIRED_TOTAL_SELECTED = 35;

    public TaskBResult analyze(
            List<SelectedStudent> selections,
            CollaborationGraph graph
    ) {
        Map<Community, List<SelectedStudent>> grouped =
                validateAndGroup(selections);
        List<String> selectedIds = collectSelectedIds(grouped);

        List<SelectedStudent> selectedA = grouped.get(Community.A);
        List<SelectedStudent> selectedB = grouped.get(Community.B);
        String highestA = selectedA.get(0).getStudentId();
        String lowestA = selectedA.get(selectedA.size() - 1).getStudentId();
        String highestB = selectedB.get(0).getStudentId();

        PathResult case1 = graph.shortestPath(highestA, highestB);
        PathResult case2 = graph.shortestPath(highestA, lowestA);
        List<String> case3 = selectedInStartingComponent(
                highestA,
                selectedIds,
                graph
        );

        List<String> absent = new ArrayList<>();
        for (String selectedId : selectedIds) {
            if (!graph.containsVertex(selectedId)) {
                absent.add(selectedId);
            }
        }

        List<SelectedComponentGroup> groups = representedComponents(
                selectedIds,
                graph
        );
        int largestSelectedCount = 0;
        for (SelectedComponentGroup group : groups) {
            largestSelectedCount = Math.max(
                    largestSelectedCount,
                    group.getSelectedStudentCount()
            );
        }
        double largestShare = (double) largestSelectedCount / selectedIds.size();
        String conclusion = groups.size() <= 3 && largestShare >= 0.60
                ? "The selected students are concentrated in a small number "
                        + "of connected components."
                : "The selected students are distributed across multiple "
                        + "connected components.";

        return new TaskBResult(
                selectedIds.size(),
                case1,
                case2,
                case3,
                groups,
                absent,
                selectedIds.size() - absent.size(),
                largestShare,
                conclusion
        );
    }

    private Map<Community, List<SelectedStudent>> validateAndGroup(
            List<SelectedStudent> selections
    ) {
        if (selections == null || selections.size() != REQUIRED_TOTAL_SELECTED) {
            throw new IllegalArgumentException(
                    "exactly " + REQUIRED_TOTAL_SELECTED
                            + " selected students are required"
            );
        }

        Map<Community, List<SelectedStudent>> grouped =
                new EnumMap<>(Community.class);
        for (Community community : Community.values()) {
            grouped.put(community, new ArrayList<>());
        }
        for (SelectedStudent student : selections) {
            grouped.get(student.getCommunity()).add(student);
        }

        for (Community community : Community.values()) {
            List<SelectedStudent> students = grouped.get(community);
            students.sort(Comparator.comparingInt(SelectedStudent::getRank));
            if (students.size() != community.getSelectionSize()) {
                throw new IllegalArgumentException(
                        "Community " + community + " requires "
                                + community.getSelectionSize() + " students"
                );
            }
            for (int index = 0; index < students.size(); index++) {
                if (students.get(index).getRank() != index + 1) {
                    throw new IllegalArgumentException(
                            "Community " + community
                                    + " ranks must be consecutive from 1"
                    );
                }
            }
        }
        return grouped;
    }

    private List<String> collectSelectedIds(
            Map<Community, List<SelectedStudent>> grouped
    ) {
        List<String> ids = new ArrayList<>();
        for (Community community : Community.values()) {
            for (SelectedStudent student : grouped.get(community)) {
                ids.add(student.getStudentId());
            }
        }
        return ids;
    }

    private List<String> selectedInStartingComponent(
            String start,
            List<String> selectedIds,
            CollaborationGraph graph
    ) {
        List<String> result = new ArrayList<>();
        if (!graph.containsVertex(start)) {
            return result;
        }
        Set<String> component = graph.connectedComponent(start);
        for (String selectedId : selectedIds) {
            if (component.contains(selectedId)) {
                result.add(selectedId);
            }
        }
        return result;
    }

    private List<SelectedComponentGroup> representedComponents(
            List<String> selectedIds,
            CollaborationGraph graph
    ) {
        List<SelectedComponentGroup> groups = new ArrayList<>();
        int number = 1;
        for (Set<String> component : graph.connectedComponents()) {
            List<String> selected = new ArrayList<>();
            for (String selectedId : selectedIds) {
                if (component.contains(selectedId)) {
                    selected.add(selectedId);
                }
            }
            if (!selected.isEmpty()) {
                groups.add(new SelectedComponentGroup(
                        number,
                        component.iterator().next(),
                        component.size(),
                        selected
                ));
                number++;
            }
        }
        return groups;
    }
}
