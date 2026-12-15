package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;
import patmal.workshops.student.impl.model.InstructorImpl;

import java.util.ArrayList;
import java.util.List;

/** The rules of the instructors. The data itself is kept in the repository. */
@Component
public class InstructorManager {
    private static final Logger log = LogManager.getLogger(InstructorManager.class);

    private final RepositoryManager repository;

    @Autowired
    public InstructorManager(RepositoryManager repository) {
        this.repository = repository;
    }

    public Instructor createInstructor(String id, String name, String email) {
        if (id == null) {
            throw Rules.rejected("Instructor id must not be null");
        }
        if (repository.findInstructor(id) != null) {
            throw Rules.rejected("Instructor with id " + id + " already exists");
        }
        Rules.validateEmail(email, "instructor " + id);

        InstructorImpl instructor = new InstructorImpl(id, name, email);
        repository.saveInstructor(instructor);
        log.info("Created instructor {} ({}, {})", id, name, email);
        return instructor;
    }

    public List<Instructor> getInstructors() {
        return new ArrayList<>(repository.findAllInstructors());
    }

    /** null if unknown */
    public Instructor getInstructor(String id) {
        return repository.findInstructor(id);
    }
}