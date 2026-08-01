package model;

import java.util.Objects;

public final class SelectedStudent {
    private final Community community;
    private final int rank;
    private final String studentId;

    public SelectedStudent(
            Community community,
            int rank,
            String studentId
    ) {
        this.community = Objects.requireNonNull(community, "community");
        if (rank < 1) {
            throw new IllegalArgumentException("rank must be positive");
        }
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("studentId must not be blank");
        }
        this.rank = rank;
        this.studentId = studentId;
    }

    public Community getCommunity() {
        return community;
    }

    public int getRank() {
        return rank;
    }

    public String getStudentId() {
        return studentId;
    }
}
