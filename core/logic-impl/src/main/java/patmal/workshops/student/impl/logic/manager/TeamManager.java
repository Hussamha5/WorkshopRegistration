package patmal.workshops.student.impl.logic.manager;

import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.logic.repository.RepositoryManager;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The rules of the teams, including the limits of EX3.
 * The three limits come from application.properties through @Value.
 */
@Component
public class TeamManager {
    private static final Logger log = LogManager.getLogger(TeamManager.class);

    private final RepositoryManager repository;
    private final int minStudentsInTeam;
    private final int maxStudentsInTeam;
    private final int maxStudentsPerInstructor;

    @Autowired
    public TeamManager(RepositoryManager repository,
                       @Value("${team.min-students:1}") int minStudentsInTeam,
                       @Value("${team.max-students:3}") int maxStudentsInTeam,
                       @Value("${instructor.max-students:5}") int maxStudentsPerInstructor) {
        this.repository = repository;
        this.minStudentsInTeam = minStudentsInTeam;
        this.maxStudentsInTeam = maxStudentsInTeam;
        this.maxStudentsPerInstructor = maxStudentsPerInstructor;
    }

    /** Called by the container after the bean is built. Bad settings stop the container from starting. */
    @PostConstruct
    public void checkSettings() {
        log.info("Team settings: team.min-students={}, team.max-students={}, instructor.max-students={}",
                minStudentsInTeam, maxStudentsInTeam, maxStudentsPerInstructor);
        if (minStudentsInTeam <= 0) {
            throw new IllegalStateException("team.min-students must be positive, but is " + minStudentsInTeam);
        }
        if (maxStudentsInTeam < minStudentsInTeam) {
            throw new IllegalStateException("team.max-students (" + maxStudentsInTeam
                    + ") must not be smaller than team.min-students (" + minStudentsInTeam + ")");
        }
        if (maxStudentsPerInstructor < minStudentsInTeam) {
            throw new IllegalStateException("instructor.max-students (" + maxStudentsPerInstructor
                    + ") must not be smaller than team.min-students (" + minStudentsInTeam + ")");
        }
    }

    public Team createTeam(String name, Workshop workshop, List<String> members) {
        // 1. validate EVERYTHING before changing anything (and before taking an id)
        if (workshop == null) {
            throw Rules.rejected("Workshop must not be null");
        }
        WorkshopImpl myWorkshop = repository.findWorkshop(workshop.getId());
        if (myWorkshop == null) {
            throw Rules.rejected("Unknown workshop " + workshop.getId());
        }

        // new rule: the workshop must already have an instructor
        Instructor instructor = myWorkshop.getInstructor();
        if (instructor == null) {
            throw Rules.rejected("Workshop " + myWorkshop.getId() + " has no instructor yet");
        }

        // new rules: team size limits
        int size = members == null ? 0 : members.size();
        if (size < minStudentsInTeam) {
            throw Rules.rejected("A team must have at least " + minStudentsInTeam + " student(s), but has " + size);
        }
        if (size > maxStudentsInTeam) {
            throw Rules.rejected("A team can have at most " + maxStudentsInTeam + " students, but has " + size);
        }

        List<StudentImpl> toAdd = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String studentId : members) {
            if (!seen.add(studentId)) {
                throw Rules.rejected("Student " + studentId + " is listed twice");
            }
            StudentImpl student = repository.findStudent(studentId);
            if (student == null) {
                throw Rules.rejected("Unknown student " + studentId);
            }
            if (student.getTeam() != null) {
                throw Rules.rejected("Student " + studentId + " is already in a team");
            }
            toAdd.add(student);
        }

        // new rule: students of one instructor, over all his/her workshops
        int current = countStudentsOfInstructor(instructor.getId());
        if (current + toAdd.size() > maxStudentsPerInstructor) {
            throw Rules.rejected("Instructor " + instructor.getId() + " already has " + current
                    + " students; " + toAdd.size() + " more would pass the limit of " + maxStudentsPerInstructor);
        }

        // 2. everything is valid - now take an id and apply the changes
        TeamImpl team = new TeamImpl(repository.nextTeamId(), name, myWorkshop);
        for (StudentImpl student : toAdd) {
            team.addStudent(student);
            student.setTeam(team);
        }
        repository.saveTeam(team);
        log.info("Created team {} ({}) in workshop {} with students {}", team.getId(), name, myWorkshop.getId(), members);
        return team;
    }

    public List<Team> getTeams() {
        return new ArrayList<>(repository.findAllTeams());
    }

    /** null if unknown */
    public Team getTeam(Integer id) {
        return repository.findTeam(id);
    }

    /**
     * How many students the instructor has, over all his/her workshops.
     * A student is in one team only, so adding up the team sizes counts every student once.
     */
    private int countStudentsOfInstructor(String instructorId) {
        int count = 0;
        for (TeamImpl team : repository.findAllTeams()) {
            Instructor teamInstructor = team.getWorkshop().getInstructor();
            if (teamInstructor != null && teamInstructor.getId().equals(instructorId)) {
                count += team.getStudents().size();
            }
        }
        return count;
    }
}