package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;

import java.util.ArrayList;
import java.util.List;

/**
 * The rules of the students and the queries about students.
 * Unknown keys policy: an unknown id returns null (getStudent) or an empty list (getStudentsOfX).
 */
@Component
public class StudentManager {
    private static final Logger log = LogManager.getLogger(StudentManager.class);

    private final RepositoryManager repository;

    @Autowired
    public StudentManager(RepositoryManager repository) {
        this.repository = repository;
    }

    public Student createStudent(String id, String name, String email) {
        if (id == null) {
            throw Rules.rejected("Student id must not be null");
        }
        if (repository.findStudent(id) != null) {
            throw Rules.rejected("Student with id " + id + " already exists");
        }
        Rules.validateEmail(email, "student " + id);

        StudentImpl student = new StudentImpl(id, name, email);
        repository.saveStudent(student);
        log.info("Created student {} ({}, {})", id, name, email);
        return student;
    }

    public List<Student> getStudents() {
        return new ArrayList<>(repository.findAllStudents());
    }

    /** null if unknown */
    public Student getStudent(String id) {
        return repository.findStudent(id);
    }

    public List<Student> getFreeStudents() {
        List<Student> result = new ArrayList<>();
        for (StudentImpl student : repository.findAllStudents()) {
            if (student.getTeam() == null) {
                result.add(student);
            }
        }
        return result;
    }

    public List<Student> getStudentsOfInstructor(String instructorId) {
        List<Student> result = new ArrayList<>();
        InstructorImpl instructor = repository.findInstructor(instructorId);
        if (instructor == null) {
            return result; // unknown instructor -> empty list
        }
        for (Workshop workshop : instructor.getWorkshops()) {
            for (Student student : getStudentsOfWorkshop(workshop.getId())) {
                if (!result.contains(student)) {
                    result.add(student);
                }
            }
        }
        return result;
    }

    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        List<Student> result = new ArrayList<>();
        for (TeamImpl team : repository.findAllTeams()) {
            if (team.getWorkshop().getId().equals(workshopId)) {
                for (Student student : team.getStudents()) {
                    if (!result.contains(student)) {
                        result.add(student);
                    }
                }
            }
        }
        return result; // unknown workshop -> empty list
    }
}