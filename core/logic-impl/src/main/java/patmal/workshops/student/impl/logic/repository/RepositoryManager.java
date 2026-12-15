package patmal.workshops.student.impl.logic.repository;

import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.List;

/**
 * The only place that stores and finds the data of the system.
 *
 * The managers depend on this interface only. Today it is implemented in memory
 * (InMemoryRepositoryManager); in the next exercises a database implementation
 * replaces it, and the managers do not need to change.
 *
 * Lookups with an unknown id return null. The find-all methods return a new list
 * in creation order.
 */
public interface RepositoryManager {

    // ---------------- instructors ----------------
    void saveInstructor(InstructorImpl instructor);

    InstructorImpl findInstructor(String id);

    List<InstructorImpl> findAllInstructors();

    // ---------------- students ----------------
    void saveStudent(StudentImpl student);

    StudentImpl findStudent(String id);

    List<StudentImpl> findAllStudents();

    // ---------------- workshops ----------------
    /** Hands out the next workshop id. Call it only after all the checks passed. */
    int nextWorkshopId();

    void saveWorkshop(WorkshopImpl workshop);

    WorkshopImpl findWorkshop(Integer id);

    List<WorkshopImpl> findAllWorkshops();

    // ---------------- teams ----------------
    /** Hands out the next team id. Call it only after all the checks passed. */
    int nextTeamId();

    void saveTeam(TeamImpl team);

    TeamImpl findTeam(Integer id);

    List<TeamImpl> findAllTeams();
}