package io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import model.StudentLink;

public final class LinkCsvReader {
    private static final String EXPECTED_HEADER = "student_1,student_2";

    public List<StudentLink> read(Path path) throws CsvDataException {
        Objects.requireNonNull(path, "path");
        List<StudentLink> links = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                path,
                StandardCharsets.UTF_8
        )) {
            String header = reader.readLine();
            if (header == null) {
                throw error(path, 1, "file is empty");
            }
            if (!EXPECTED_HEADER.equals(header.trim())) {
                throw error(
                        path,
                        1,
                        "expected header '" + EXPECTED_HEADER + "'"
                );
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                links.add(parseRow(path, line, lineNumber));
            }
        } catch (CsvDataException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new CsvDataException(
                    path + ": could not read CSV file",
                    exception
            );
        }

        return links;
    }

    private StudentLink parseRow(
            Path path,
            String line,
            int lineNumber
    ) throws CsvDataException {
        String[] columns = line.split(",", -1);
        if (columns.length != 2) {
            throw error(path, lineNumber, "expected exactly 2 columns");
        }

        String student1 = columns[0].trim();
        String student2 = columns[1].trim();
        if (student1.isEmpty() || student2.isEmpty()) {
            throw error(
                    path,
                    lineNumber,
                    "student_1 and student_2 must not be blank"
            );
        }

        return new StudentLink(student1, student2);
    }

    private CsvDataException error(
            Path path,
            int lineNumber,
            String message
    ) {
        return new CsvDataException(
                path + ": line " + lineNumber + ": " + message
        );
    }
}
