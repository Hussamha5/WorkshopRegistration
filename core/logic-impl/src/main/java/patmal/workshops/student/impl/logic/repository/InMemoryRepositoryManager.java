package patmal.workshops.student.impl.logic.repository;

import jakarta.annotation.PreDestroy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory implementation of the repository: the data lives in maps.
 * LinkedHashMap keeps the creation order.
 *
 * It is a singleton bean, so every container (= every system) has exactly one of it,
 * with its own maps. Nothing here is static, so two systems never share data.
 */
@Repository
public class InMemoryRepositoryManager implements RepositoryManager {
    private static final Logger log = LogManager.getLogger(InMemoryRepositoryManager.class);

    // LinkedHashMap keeps creation order
    private final Map<String, InstructorImpl> instructors = new LinkedHashMap<>();
    private final Map<String, StudentImpl> students = new LinkedHashMap<>();
    private final Map<Integer, WorkshopImpl> workshops = new LinkedHashMap<>();
    private final Map<Integer, TeamImpl> teams = new LinkedHashMap<>();

    private int nextWorkshopId = 1;
    private int nextTeamId = 1;

    // ---------------- instructors ----------------

    @Override
    public void saveInstructor(InstructorImpl instructor) {
        instructors.put(instructor.getId(), instructor);
    }

    @Override
    public InstructorImpl findInstructor(String id) {
        return instructors.get(id); // null if unknown
    }

    @Override
    public List<InstructorImpl> findAllInstructors() {
        return new ArrayList<>(instructors.values());
    }

    // ---------------- students ----------------

    @Override
    public void saveStudent(StudentImpl student) {
        students.put(student.getId(), student);
    }

    @Override
    public StudentImpl findStudent(String id) {
        return students.get(id); // null if unknown
    }

    @Override
    public List<StudentImpl> findAllStudents() {
        return new ArrayList<>(students.values());
    }

    // ---------------- workshops ----------------

    @Override
    public int nextWorkshopId() {
        return nextWorkshopId++;
    }

    @Override
    public void saveWorkshop(WorkshopImpl workshop) {
        workshops.put(workshop.getId(), workshop);
    }

    @Override
    public WorkshopImpl findWorkshop(Integer id) {
        return workshops.get(id); // null if unknown
    }

    @Override
    public List<WorkshopImpl> findAllWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    // ---------------- teams ----------------

    @Override
    public int nextTeamId() {
        return nextTeamId++;
    }

    @Override
    public void saveTeam(TeamImpl team) {
        teams.put(team.getId(), team);
    }

    @Override
    public TeamImpl findTeam(Integer id) {
        return teams.get(id); // null if unknown
    }

    @Override
    public List<TeamImpl> findAllTeams() {
        return new ArrayList<>(teams.values());
    }

    // ---------------- lifecycle (bonus 8.2) ----------------

    /** Called by the container right before it closes. */
    @PreDestroy
    public void logContentOnClose() {
        log.info("Container is closing. The repository holds {} students, {} teams and {} workshops",
                students.size(), teams.size(), workshops.size());
    }
}