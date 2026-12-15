package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** The JSON export. Reads the data from the repository and lets JsonExporter build and write the files. */
@Component
public class ExportManager {
    private static final Logger log = LogManager.getLogger(ExportManager.class);

    private final RepositoryManager repository;
    private final JsonExporter jsonExporter;

    @Autowired
    public ExportManager(RepositoryManager repository, JsonExporter jsonExporter) {
        this.repository = repository;
        this.jsonExporter = jsonExporter;
    }

    public void exportInstructorsDataToJson(File targetFileName) {
        List<Instructor> instructors = new ArrayList<>(repository.findAllInstructors());
        jsonExporter.write(targetFileName, jsonExporter.buildInstructors(instructors, teams()));
        log.info("Exported {} instructors to {}", instructors.size(), targetFileName);
    }

    public void exportStudentsDataToJson(File targetFileName) {
        List<Student> students = new ArrayList<>(repository.findAllStudents());
        jsonExporter.write(targetFileName, jsonExporter.buildStudents(students, teams()));
        log.info("Exported {} students to {}", students.size(), targetFileName);
    }

    public void exportTeamsDataToJson(File targetFileName) {
        List<Team> teams = teams();
        jsonExporter.write(targetFileName, jsonExporter.buildTeams(teams));
        log.info("Exported {} teams to {}", teams.size(), targetFileName);
    }

    private List<Team> teams() {
        return new ArrayList<>(repository.findAllTeams());
    }
}