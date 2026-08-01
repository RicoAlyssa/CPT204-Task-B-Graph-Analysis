package io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.Community;
import model.SelectedStudent;

public final class SelectedStudentCsvReader {
    private static final String EXPECTED_HEADER =
            "community,rank,student_id";

    public List<SelectedStudent> read(Path path) throws CsvDataException {
        List<SelectedStudent> students = new ArrayList<>();
        Set<String> studentIds = new HashSet<>();
        Set<String> communityRanks = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(
                path,
                StandardCharsets.UTF_8
        )) {
            String header = reader.readLine();
            if (header == null || !EXPECTED_HEADER.equals(header.trim())) {
                throw error(path, 1, "expected header '" + EXPECTED_HEADER + "'");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] columns = line.split(",", -1);
                if (columns.length != 3) {
                    throw error(path, lineNumber, "expected exactly 3 columns");
                }

                Community community;
                int rank;
                try {
                    community = Community.valueOf(columns[0].trim());
                    rank = Integer.parseInt(columns[1].trim());
                } catch (IllegalArgumentException exception) {
                    throw error(path, lineNumber, "invalid community or rank");
                }
                String studentId = columns[2].trim();
                SelectedStudent student;
                try {
                    student = new SelectedStudent(community, rank, studentId);
                } catch (IllegalArgumentException exception) {
                    throw error(path, lineNumber, exception.getMessage());
                }

                if (!studentIds.add(studentId)) {
                    throw error(path, lineNumber, "duplicate student ID");
                }
                if (!communityRanks.add(community + ":" + rank)) {
                    throw error(path, lineNumber, "duplicate community rank");
                }
                students.add(student);
            }
        } catch (CsvDataException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new CsvDataException(path + ": could not read CSV file", exception);
        }
        return students;
    }

    private CsvDataException error(Path path, int line, String message) {
        return new CsvDataException(path + ": line " + line + ": " + message);
    }
}
