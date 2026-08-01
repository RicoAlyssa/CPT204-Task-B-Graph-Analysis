package model;

import java.util.Objects;

public final class StudentLink {
    private final String student1;
    private final String student2;

    public StudentLink(String student1, String student2) {
        if (student1 == null || student1.isBlank()) {
            throw new IllegalArgumentException("student1 must not be blank");
        }
        if (student2 == null || student2.isBlank()) {
            throw new IllegalArgumentException("student2 must not be blank");
        }
        this.student1 = student1;
        this.student2 = student2;
    }

    public String getStudent1() {
        return student1;
    }

    public String getStudent2() {
        return student2;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StudentLink)) {
            return false;
        }
        StudentLink link = (StudentLink) other;
        return student1.equals(link.student1)
                && student2.equals(link.student2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(student1, student2);
    }

    @Override
    public String toString() {
        return student1 + " -- " + student2;
    }
}
