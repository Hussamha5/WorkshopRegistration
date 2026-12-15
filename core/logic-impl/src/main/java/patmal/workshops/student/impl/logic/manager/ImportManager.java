package patmal.workshops.student.impl.logic.manager;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The CSV import of students. Every line is registered through the StudentManager,
 * so it follows exactly the rules of createStudent.
 */
@Component
public class ImportManager {
    private static final Logger log = LogManager.getLogger(ImportManager.class);

    private final StudentManager studentManager;

    @Autowired
    public ImportManager(StudentManager studentManager) {
        this.studentManager = studentManager;
    }

    /**
     * Registers students from a UTF-8 CSV file with the header line "id,name,email".
     * The import stops at the first rejected line; the students of the lines before it stay registered.
     */
    public List<Student> importStudentDataFromFile(File source) {
        if (source == null) {
            throw Rules.rejected("Source file must not be null");
        }
        List<Student> imported = new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(source.toPath(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.parse(reader)) {

            Iterator<CSVRecord> lines = parser.iterator();
            if (!lines.hasNext()) {
                throw Rules.rejected("The file " + source + " is empty (no header line)");
            }
            checkHeader(lines.next(), source);

            while (lines.hasNext()) {
                CSVRecord line = lines.next();
                if (line.size() != 3) {
                    throw Rules.rejected("Line " + line.getRecordNumber() + " of " + source
                            + " must have exactly 3 values (id, name, email) but has " + line.size());
                }
                imported.add(studentManager.createStudent(line.get(0), line.get(1), line.get(2)));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read the file " + source, e);
        }
        log.info("Imported {} students from {}", imported.size(), source);
        return imported;
    }

    private void checkHeader(CSVRecord header, File source) {
        String first = header.size() > 0 ? header.get(0).replace("\uFEFF", "") : ""; // ignore a UTF-8 BOM
        boolean ok = header.size() == 3
                && first.equals("id")
                && header.get(1).equals("name")
                && header.get(2).equals("email");
        if (!ok) {
            throw Rules.rejected("Wrong header line in " + source + ": expected id,name,email");
        }
    }
}