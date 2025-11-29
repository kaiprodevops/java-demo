package com.algonquincollege.cst8277.ejb;

import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_KEY_SIZE;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_PROPERTY_ALGORITHM;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_PROPERTY_ITERATIONS;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_SALT_SIZE;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER_PASSWORD;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER_PREFIX;
import static com.algonquincollege.cst8277.utility.MyConstants.PARAM1;
import static com.algonquincollege.cst8277.utility.MyConstants.PROPERTY_ALGORITHM;
import static com.algonquincollege.cst8277.utility.MyConstants.PROPERTY_ITERATIONS;
import static com.algonquincollege.cst8277.utility.MyConstants.PROPERTY_KEY_SIZE;
import static com.algonquincollege.cst8277.utility.MyConstants.PROPERTY_SALT_SIZE;
import static com.algonquincollege.cst8277.utility.MyConstants.PU_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.USER_ROLE;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.ejb.Singleton;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.transaction.Transactional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.algonquincollege.cst8277.entity.Course;
import com.algonquincollege.cst8277.entity.CourseRegistration;
import com.algonquincollege.cst8277.entity.Professor;
import com.algonquincollege.cst8277.entity.SecurityRole;
import com.algonquincollege.cst8277.entity.SecurityUser;
import com.algonquincollege.cst8277.entity.Student;
import com.algonquincollege.cst8277.entity.StudentClub;

@Singleton
public class ACMECollegeService implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LogManager.getLogger();
    private static final String READ_ALL_PROGRAMS = "SELECT name FROM program";
    
    @PersistenceContext(name = PU_NAME)
    protected EntityManager em;
    
    @Inject
    protected Pbkdf2PasswordHash pbAndjPasswordHash;

    // --- Student CRUD ---
    public List<Student> getAllStudents() {
        return em.createNamedQuery(Student.ALL_STUDENTS_QUERY_NAME, Student.class).getResultList();
    }

    public Student getStudentById(int id) {
        List<Student> students = em.createNamedQuery(Student.QUERY_STUDENT_BY_ID, Student.class)
            .setParameter("param1", id).getResultList();
        return students.isEmpty() ? null : students.get(0);
    }

    @Transactional
    public Student persistStudent(Student newStudent) {
        LOG.debug("Persisting new student: {}", newStudent.getEmail());
        em.persist(newStudent);
        buildUserForNewStudent(newStudent);
        return newStudent;
    }

    @Transactional
    public void buildUserForNewStudent(Student newStudent) {
        SecurityUser userForNewStudent = new SecurityUser();
        userForNewStudent.setUsername(
            DEFAULT_USER_PREFIX + "_" + newStudent.getFirstName() + "." + newStudent.getLastName());
        
        Map<String, String> pbAndjProperties = new HashMap<>();
        pbAndjProperties.put(PROPERTY_ALGORITHM, DEFAULT_PROPERTY_ALGORITHM);
        pbAndjProperties.put(PROPERTY_ITERATIONS, DEFAULT_PROPERTY_ITERATIONS);
        pbAndjProperties.put(PROPERTY_SALT_SIZE, DEFAULT_SALT_SIZE);
        pbAndjProperties.put(PROPERTY_KEY_SIZE, DEFAULT_KEY_SIZE);
        
        pbAndjPasswordHash.initialize(pbAndjProperties);
        String pwHash = pbAndjPasswordHash.generate(DEFAULT_USER_PASSWORD.toCharArray());
        
        userForNewStudent.setPwHash(pwHash);
        userForNewStudent.setStudent(newStudent);
        
        SecurityRole userRole = em.createNamedQuery(SecurityRole.SECURITY_ROLE_BY_NAME, SecurityRole.class)
                                    .setParameter(PARAM1, USER_ROLE)
                                    .getSingleResult();
        
        userForNewStudent.getRoles().add(userRole);
        userRole.getUsers().add(userForNewStudent);
        
        em.persist(userForNewStudent);
    }

    @Transactional
    public Student updateStudentById(int id, Student studentWithUpdates) {
        Student studentToBeUpdated = getStudentById(id);
        if (studentToBeUpdated != null) {
            studentToBeUpdated.setFirstName(studentWithUpdates.getFirstName());
            studentToBeUpdated.setLastName(studentWithUpdates.getLastName());
            studentToBeUpdated.setEmail(studentWithUpdates.getEmail());
            studentToBeUpdated.setPhone(studentWithUpdates.getPhone());
            studentToBeUpdated.setProgram(studentWithUpdates.getProgram());
            em.merge(studentToBeUpdated);
        }
        return studentToBeUpdated;
    }

    @Transactional
    public Student deleteStudentById(int id) {
        Student student = getStudentById(id);
        if (student != null) {
            TypedQuery<SecurityUser> findUser = em.createNamedQuery(SecurityUser.SECURITY_USER_BY_STUDENT_ID, SecurityUser.class)
                                                  .setParameter(PARAM1, id);
            List<SecurityUser> sUsers = findUser.getResultList();
            if (!sUsers.isEmpty()) {
                em.remove(sUsers.get(0));
            }
            em.remove(student);
        }
        return student;
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getAllPrograms() {
        try {
            return (List<String>) em.createNativeQuery(READ_ALL_PROGRAMS).getResultList();
        } catch (Exception e) {
            // FIX: Use the logger to record the error instead of silently swallowing it
            LOG.error("Error retrieving programs from database", e);
            return Collections.emptyList();
        }
    }

    // --- Course CRUD ---
    public List<Course> getAllCourses() {
        return em.createNamedQuery(Course.ALL_COURSES_QUERY, Course.class).getResultList();
    }

    public Course getCourseById(int id) {
        return em.find(Course.class, id);
    }

    @Transactional
    public Course persistCourse(Course newCourse) {
        em.persist(newCourse);
        return newCourse;
    }

    @Transactional
    public Course updateCourseById(int id, Course courseWithUpdates) {
        Course courseToBeUpdated = getCourseById(id);
        if (courseToBeUpdated != null) {
            courseToBeUpdated.setCourseCode(courseWithUpdates.getCourseCode());
            courseToBeUpdated.setCourseTitle(courseWithUpdates.getCourseTitle());
            courseToBeUpdated.setCreditUnits(courseWithUpdates.getCreditUnits());
            courseToBeUpdated.setOnline(courseWithUpdates.getOnline());
            em.merge(courseToBeUpdated);
        }
        return courseToBeUpdated;
    }

    @Transactional
    public Course deleteCourseById(int id) {
        Course course = getCourseById(id);
        if (course != null) {
            em.remove(course);
        }
        return course;
    }

    // --- Professor CRUD ---
    public List<Professor> getAllProfessors() {
        return em.createNamedQuery(Professor.ALL_PROFESSORS_QUERY, Professor.class).getResultList();
    }

    public Professor getProfessorById(int id) {
        return em.find(Professor.class, id);
    }

    @Transactional
    public Professor persistProfessor(Professor newProfessor) {
        em.persist(newProfessor);
        return newProfessor;
    }

    @Transactional
    public Professor updateProfessorById(int id, Professor professorWithUpdates) {
        Professor professorToBeUpdated = getProfessorById(id);
        if (professorToBeUpdated != null) {
            professorToBeUpdated.setFirstName(professorWithUpdates.getFirstName());
            professorToBeUpdated.setLastName(professorWithUpdates.getLastName());
            professorToBeUpdated.setDegree(professorWithUpdates.getDegree());
            em.merge(professorToBeUpdated);
        }
        return professorToBeUpdated;
    }

    @Transactional
    public Professor deleteProfessorById(int id) {
        Professor professor = getProfessorById(id);
        if (professor != null) {
            em.remove(professor);
        }
        return professor;
    }

    // --- StudentClub CRUD ---
    public List<StudentClub> getAllStudentClubs() {
        // Correct Fetch Strategy: Use NamedQuery with LEFT JOIN FETCH
        return em.createNamedQuery(StudentClub.ALL_STUDENT_CLUBS_QUERY, StudentClub.class).getResultList();
    }

    public StudentClub getStudentClubById(int id) {
        List<StudentClub> clubs = em.createNamedQuery(StudentClub.SPECIFIC_STUDENT_CLUB_QUERY, StudentClub.class)
                .setParameter("param1", id)
                .getResultList();
        return clubs.isEmpty() ? null : clubs.get(0);
    }

    @Transactional
    public StudentClub persistStudentClub(StudentClub newStudentClub) {
        em.persist(newStudentClub);
        em.flush();
        em.refresh(newStudentClub);
        return newStudentClub;
    }

    @Transactional
    public StudentClub updateStudentClubById(int id, StudentClub studentClubWithUpdates) {
        StudentClub studentClubToBeUpdated = getStudentClubById(id);
        if (studentClubToBeUpdated != null) {
            studentClubToBeUpdated.setName(studentClubWithUpdates.getName());
            studentClubToBeUpdated.setDesc(studentClubWithUpdates.getDesc());
            em.merge(studentClubToBeUpdated);
        }
        return studentClubToBeUpdated;
    }

    @Transactional
    public StudentClub deleteStudentClubById(int id) {
        StudentClub studentClub = getStudentClubById(id);
        if (studentClub != null) {
            em.remove(studentClub);
        }
        return studentClub;
    }
    
    // New Method for Club Membership Registration
    @Transactional
    public StudentClub saveStudentClubRelationship(int studentId, int clubId) {
        LOG.debug("Creating relationship: Student ID {} -> Club ID {}", studentId, clubId);
        Student student = getStudentById(studentId);
        StudentClub club = getStudentClubById(clubId);
        if (student != null && club != null) {
            if (!club.getStudentMembers().contains(student)) {
                club.getStudentMembers().add(student);
            }
            if (!student.getStudentClubs().contains(club)) {
                student.getStudentClubs().add(club);
            }
            em.merge(student);
            em.merge(club);
        }
        return club;
    }

    // --- CourseRegistration CRUD ---
    public List<CourseRegistration> getAllCourseRegistrations() {
        return em.createNamedQuery(CourseRegistration.ALL_COURSE_REGISTRATIONS_QUERY_NAME, CourseRegistration.class).getResultList();
    }
    
    public List<CourseRegistration> getCourseRegistrationsForStudent(int studentId) {
        TypedQuery<CourseRegistration> query = em.createQuery(
            "SELECT cr FROM CourseRegistration cr WHERE cr.student.id = :studentId", CourseRegistration.class);
        query.setParameter("studentId", studentId);
        return query.getResultList();
    }

    @Transactional
    public CourseRegistration persistCourseRegistration(CourseRegistration newCourseRegistration) {
        // Fetch managed entities from database
        Student managedStudent = null;
        Course managedCourse = null;
        
        if (newCourseRegistration.getStudent() != null && newCourseRegistration.getStudent().getId() > 0) {
            managedStudent = getStudentById(newCourseRegistration.getStudent().getId());
        }
        
        if (newCourseRegistration.getCourse() != null && newCourseRegistration.getCourse().getId() > 0) {
            managedCourse = getCourseById(newCourseRegistration.getCourse().getId());
        }
        
        if (managedStudent == null || managedCourse == null) {
            throw new IllegalArgumentException("Student or Course not found");
        }
        
        // Create new CourseRegistration with managed entities
        CourseRegistration registration = new CourseRegistration();
        registration.setStudent(managedStudent);
        registration.setCourse(managedCourse);
        registration.setYear(newCourseRegistration.getYear());
        registration.setSemester(newCourseRegistration.getSemester());
        registration.setLetterGrade(newCourseRegistration.getLetterGrade());
        
        if (newCourseRegistration.getProfessor() != null && newCourseRegistration.getProfessor().getId() > 0) {
            Professor managedProfessor = getProfessorById(newCourseRegistration.getProfessor().getId());
            registration.setProfessor(managedProfessor);
        }
        
        em.persist(registration);
        return registration;
    }

    @Transactional
    public CourseRegistration assignProfessorToCourseRegistration(int studentId, int courseId, int professorId) {
        Student student = getStudentById(studentId);
        Professor professor = getProfessorById(professorId);
        
        if (student != null && professor != null) {
            for (CourseRegistration cr : student.getCourseRegistrations()) {
                if (cr.getCourse().getId() == courseId) {
                    cr.setProfessor(professor);
                    em.merge(cr);
                    return cr;
                }
            }
        }
        return null;
    }

    @Transactional
    public CourseRegistration assignGradeToCourseRegistration(int studentId, int courseId, String grade) {
        Student student = getStudentById(studentId);
        
        if (student != null) {
            for (CourseRegistration cr : student.getCourseRegistrations()) {
                if (cr.getCourse().getId() == courseId) {
                    cr.setLetterGrade(grade);
                    em.merge(cr);
                    return cr;
                }
            }
        }
        return null;
    }
}