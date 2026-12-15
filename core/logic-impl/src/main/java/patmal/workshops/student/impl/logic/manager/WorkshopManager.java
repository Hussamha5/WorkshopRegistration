package patmal.workshops.student.impl.logic.manager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.List;

/** The rules of the workshops and of the instructor of a workshop. */
@Component
public class WorkshopManager {
    private static final Logger log = LogManager.getLogger(WorkshopManager.class);

    private final RepositoryManager repository;

    @Autowired
    public WorkshopManager(RepositoryManager repository) {
        this.repository = repository;
    }

    public Workshop createWorkshop(String name, String description) {
        WorkshopImpl workshop = new WorkshopImpl(repository.nextWorkshopId(), name, description);
        repository.saveWorkshop(workshop);
        log.info("Created workshop {} ({})", workshop.getId(), name);
        return workshop;
    }

    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        if (instructor == null || workshop == null) {
            throw Rules.rejected("Instructor and workshop must not be null");
        }
        InstructorImpl myInstructor = repository.findInstructor(instructor.getId());
        WorkshopImpl myWorkshop = repository.findWorkshop(workshop.getId());
        if (myInstructor == null) {
            throw Rules.rejected("Unknown instructor " + instructor.getId());
        }
        if (myWorkshop == null) {
            throw Rules.rejected("Unknown workshop " + workshop.getId());
        }

        // if the workshop had a different instructor before - remove it from him/her
        Instructor old = myWorkshop.getInstructor();
        if (old != null && old != myInstructor) {
            repository.findInstructor(old.getId()).removeWorkshop(myWorkshop);
        }

        // update both sides of the relation
        myWorkshop.setInstructor(myInstructor);
        myInstructor.addWorkshop(myWorkshop);
        log.info("Workshop {} is now given by instructor {}", myWorkshop.getId(), myInstructor.getId());
    }

    public List<Workshop> getWorkshops() {
        return new ArrayList<>(repository.findAllWorkshops());
    }

    /** null if unknown */
    public Workshop getWorkshop(Integer id) {
        return repository.findWorkshop(id);
    }
}