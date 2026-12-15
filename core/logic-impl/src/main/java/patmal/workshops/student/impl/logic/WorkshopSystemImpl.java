package patmal.workshops.student.impl.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.manager.ExportManager;
import patmal.workshops.student.impl.logic.manager.ImportManager;
import patmal.workshops.student.impl.logic.manager.InstructorManager;
import patmal.workshops.student.impl.logic.manager.StudentManager;
import patmal.workshops.student.impl.logic.manager.TeamManager;
import patmal.workshops.student.impl.logic.manager.WorkshopManager;

import java.io.File;
import java.util.List;

/**
 * The facade: the implementation of WorkshopSystem.
 *
 * It holds no rules and no data. Every call is passed to the manager of its area.
 * The rules are in the managers, and the data is in the repository.
 */
@Component
public class WorkshopSystemImpl implements WorkshopSystem {

    private final InstructorManager instructorManager;
    private final WorkshopManager workshopManager;
    private final StudentManager studentManager;
    private final TeamManager teamManager;
    private final ExportManager exportManager;
    private final ImportManager importManager;

    @Autowired
    public WorkshopSystemImpl(InstructorManager instructorManager,
                              WorkshopManager workshopManager,
                              StudentManager studentManager,
                              TeamManager teamManager,
                              ExportManager exportManager,
                              ImportManager importManager) {
        this.instructorManager = instructorManager;
        this.workshopManager = workshopManager;
        this.studentManager = studentManager;
        this.teamManager = teamManager;
        this.exportManager = exportManager;
        this.importManager = importManager;
    }

    // ---------------- instructors ----------------

    @Override
    public Instructor createInstructor(String id, String name, String email) {
        return instructorManager.createInstructor(id, name, email);
    }

    @Override
    public List<Instructor> getInstructors() {
        return instructorManager.getInstructors();
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructorManager.getInstructor(id);
    }

    // ---------------- workshops ----------------

    @Override
    public Workshop createWorkshop(String name, String description) {
        return workshopManager.createWorkshop(name, description);
    }

    @Override
    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        workshopManager.associateWorkshopWithInstructor(instructor, workshop);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return workshopManager.getWorkshops();
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshopManager.getWorkshop(id);
    }

    // ---------------- students ----------------

    @Override
    public Student createStudent(String id, String name, String email) {
        return studentManager.createStudent(id, name, email);
    }

    @Override
    public List<Student> getStudents() {
        return studentManager.getStudents();
    }

    @Override
    public Student getStudent(String id) {
        return studentManager.getStudent(id);
    }

    @Override
    public List<Student> getFreeStudents() {
        return studentManager.getFreeStudents();
    }

    @Override
    public List<Student> getStudentsOfInstructor(String instructorId) {
        return studentManager.getStudentsOfInstructor(instructorId);
    }

    @Override
    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        return studentManager.getStudentsOfWorkshop(workshopId);
    }

    // ---------------- teams ----------------

    @Override
    public Team createTeam(String name, Workshop workshop, List<String> members) {
        return teamManager.createTeam(name, workshop, members);
    }

    @Override
    public List<Team> getTeams() {
        return teamManager.getTeams();
    }

    @Override
    public Team getTeam(Integer id) {
        return teamManager.getTeam(id);
    }

    // ---------------- export / import ----------------

    @Override
    public void exportInstructorsDataToJson(File targetFileName) {
        exportManager.exportInstructorsDataToJson(targetFileName);
    }

    @Override
    public void exportStudentsDataToJson(File targetFileName) {
        exportManager.exportStudentsDataToJson(targetFileName);
    }

    @Override
    public void exportTeamsDataToJson(File targetFileName) {
        exportManager.exportTeamsDataToJson(targetFileName);
    }

    @Override
    public List<Student> importStudentDataFromFile(File source) {
        return importManager.importStudentDataFromFile(source);
    }
}