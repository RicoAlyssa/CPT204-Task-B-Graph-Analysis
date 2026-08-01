package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SelectedComponentGroup {
    private final int componentNumber;
    private final String representativeId;
    private final int totalVertexCount;
    private final List<String> selectedStudentIds;

    public SelectedComponentGroup(
            int componentNumber,
            String representativeId,
            int totalVertexCount,
            List<String> selectedStudentIds
    ) {
        if (componentNumber < 1) {
            throw new IllegalArgumentException(
                    "componentNumber must be positive"
            );
        }
        if (representativeId == null || representativeId.isBlank()) {
            throw new IllegalArgumentException(
                    "representativeId must not be blank"
            );
        }
        if (totalVertexCount < 1) {
            throw new IllegalArgumentException(
                    "totalVertexCount must be positive"
            );
        }
        if (selectedStudentIds == null || selectedStudentIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "a represented component needs selected students"
            );
        }

        this.componentNumber = componentNumber;
        this.representativeId = representativeId;
        this.totalVertexCount = totalVertexCount;
        this.selectedStudentIds = Collections.unmodifiableList(
                new ArrayList<>(selectedStudentIds)
        );
    }

    public int getComponentNumber() {
        return componentNumber;
    }

    public String getRepresentativeId() {
        return representativeId;
    }

    public int getTotalVertexCount() {
        return totalVertexCount;
    }

    public List<String> getSelectedStudentIds() {
        return selectedStudentIds;
    }

    public int getSelectedStudentCount() {
        return selectedStudentIds.size();
    }
}
