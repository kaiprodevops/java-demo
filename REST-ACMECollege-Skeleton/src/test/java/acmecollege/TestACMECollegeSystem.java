/********************************************************************************************************
 * File:  TestACMECollegeSystem.java
 * Course Materials CST 8277
 * Teddy Yap
 * (Original Author) Mike Norman
 *
 */
package acmecollege;

import com.algonquincollege.cst8277.entity.Student;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.logging.LoggingFeature;
import org.junit.jupiter.api.*;

import java.lang.invoke.MethodHandles;
import java.net.URI;
import java.util.List;

import static com.algonquincollege.cst8277.utility.MyConstants.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.collection.IsEmptyCollection.empty;

@SuppressWarnings("unused")

@TestMethodOrder(MethodOrderer.MethodName.class)
public class TestACMECollegeSystem {
    private static final Class<?> _thisClaz = MethodHandles.lookup().lookupClass();
    private static final Logger logger = LogManager.getLogger(_thisClaz);

    static final String HTTP_SCHEMA = "http";
    static final String HOST = "localhost";
    static final int PORT = 8080;

    // Test fixture(s)
    static URI uri;
    static HttpAuthenticationFeature adminAuth;
    static HttpAuthenticationFeature userAuth;

    @BeforeAll
    public static void oneTimeSetUp() throws Exception {
        logger.debug("oneTimeSetUp");
        uri = UriBuilder
            .fromUri(APPLICATION_CONTEXT_ROOT + APPLICATION_API_VERSION)
            .scheme(HTTP_SCHEMA)
            .host(HOST)
            .port(PORT)
            .build();
        adminAuth = HttpAuthenticationFeature.basic(DEFAULT_ADMIN_USER, DEFAULT_ADMIN_USER_PASSWORD);
        userAuth = HttpAuthenticationFeature.basic(DEFAULT_USER, DEFAULT_USER_PASSWORD);
    }

    protected WebTarget webTarget;
    @BeforeEach
    public void setUp() {
        Client client = ClientBuilder.newClient().register(MyObjectMapperProvider.class).register(new LoggingFeature());
        webTarget = client.target(uri);
    }

    @Test
    public void test01_get_all_students_with_adminrole() throws JsonMappingException, JsonProcessingException {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<Student> students = response.readEntity(new GenericType<List<Student>>(){});
        assertThat(students, is(not(empty())));
        assertThat(students.size(), is(not(0)));
    }
    
    @Test
    public void test02_get_all_students_with_userrole() {
        Response response = webTarget
            .register(userAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(403));
    }
    
    @Test
    public void test03_get_all_students_without_authentication() {
        Response response = webTarget
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(401));
    }
    
    @Test
    public void test04_add_student_with_userrole() {
        Student newStudent = new Student();
        newStudent.setFirstName("Jane");
        newStudent.setLastName("Smith");
        newStudent.setEmail("jane.smith@example.com");
        
        Response response = webTarget
            .register(userAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .post(jakarta.ws.rs.client.Entity.json(newStudent));
        assertThat(response.getStatus(), is(403));
    }
    
    @Test
    public void test05_update_student_with_adminrole() {
        Student updatedStudent = new Student();
        updatedStudent.setFirstName("Updated");
        updatedStudent.setLastName("Name");
        updatedStudent.setEmail("updated@example.com");
        updatedStudent.setPhone("9999999999");
        updatedStudent.setProgram("Software Engineering");
        
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME + "/1")
            .request()
            .put(jakarta.ws.rs.client.Entity.json(updatedStudent));
        assertThat(response.getStatus(), is(200));
        Student student = response.readEntity(Student.class);
        assertThat(student.getFirstName(), is("Updated"));
    }
    
    @Test
    public void test06_update_student_with_userrole() {
        Student updatedStudent = new Student();
        updatedStudent.setFirstName("Updated");
        updatedStudent.setLastName("Name");
        
        Response response = webTarget
            .register(userAuth)
            .path(STUDENT_RESOURCE_NAME + "/1")
            .request()
            .put(jakarta.ws.rs.client.Entity.json(updatedStudent));
        assertThat(response.getStatus(), is(403));
    }
    
    @Test
    public void test07_delete_student_with_userrole() {
        Response response = webTarget
            .register(userAuth)
            .path(STUDENT_RESOURCE_NAME + "/1")
            .request()
            .delete();
        assertThat(response.getStatus(), is(403));
    }
    
    @Test
    public void test08_get_programs_with_adminrole() {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME + "/program")
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<String> programs = response.readEntity(new GenericType<List<String>>(){});
        assertThat(programs, is(not(empty())));
    }
    
    @Test
    public void test09_get_programs_with_userrole() {
        Response response = webTarget
            .register(userAuth)
            .path(STUDENT_RESOURCE_NAME + "/program")
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<String> programs = response.readEntity(new GenericType<List<String>>(){});
        assertThat(programs, is(not(empty())));
    }
    
    @Test
    public void test10_get_programs_without_authentication() {
        Response response = webTarget
            .path(STUDENT_RESOURCE_NAME + "/program")
            .request()
            .get();
        assertThat(response.getStatus(), is(401));
    }
    
    @Test
    public void test11_get_student_response_content_type() {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        assertThat(response.getMediaType().toString(), is("application/json"));
    }
    
    @Test
    public void test12_update_student_partial_info() {
        Student updatedStudent = new Student();
        updatedStudent.setFirstName("Modified");
        updatedStudent.setLastName("Student");
        
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME + "/1")
            .request()
            .put(jakarta.ws.rs.client.Entity.json(updatedStudent));
        assertThat(response.getStatus(), is(200));
        Student student = response.readEntity(Student.class);
        assertThat(student.getFirstName(), is("Modified"));
        assertThat(student.getLastName(), is("Student"));
    }
    
    @Test
    public void test13_verify_response_headers_with_auth() {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        assertThat(response.getHeaderString("Content-Type"), is("application/json"));
    }
    
    @Test
    public void test14_get_students_list_not_null() {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<Student> students = response.readEntity(new GenericType<List<Student>>(){});
        assertThat(students, is(not((List<Student>)null)));
    }
    
    @Test
    public void test15_update_student_returns_updated_data() {
        Student updatedStudent = new Student();
        updatedStudent.setFirstName("TestUpdate");
        updatedStudent.setLastName("LastUpdate");
        
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME + "/2")
            .request()
            .put(jakarta.ws.rs.client.Entity.json(updatedStudent));
        assertThat(response.getStatus(), is(200));
        Student returnedStudent = response.readEntity(Student.class);
        assertThat(returnedStudent, is(not((Student)null)));
    }
    
    @Test
    public void test16_user_cannot_access_programs_without_auth() {
        Response response = webTarget
            .path(STUDENT_RESOURCE_NAME + "/program")
            .request()
            .get();
        assertThat(response.getStatus(), is(401));
    }
    
    @Test
    public void test17_admin_can_read_student_list() {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<Student> students = response.readEntity(new GenericType<List<Student>>(){});
        assertThat(students, is(not(empty())));
        assertThat(students.size(), is(not(0)));
        assertThat(students.get(0).getId(), is(not(0)));
    }
    
    @Test
    public void test18_user_forbidden_from_student_list() {
        Response response = webTarget
            .register(userAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(403));
    }
    
    @Test
    public void test19_unauthorized_put_request() {
        Student updatedStudent = new Student();
        updatedStudent.setFirstName("Unauthorized");
        updatedStudent.setLastName("User");
        
        Response response = webTarget
            .path(STUDENT_RESOURCE_NAME + "/1")
            .request()
            .put(jakarta.ws.rs.client.Entity.json(updatedStudent));
        assertThat(response.getStatus(), is(401));
    }
    
    @Test
    public void test20_unauthorized_delete_request() {
        Response response = webTarget
            .path(STUDENT_RESOURCE_NAME + "/1")
            .request()
            .delete();
        assertThat(response.getStatus(), is(401));
    }
    
    @Test
    public void test21_user_forbidden_delete() {
        Response response = webTarget
            .register(userAuth)
            .path(STUDENT_RESOURCE_NAME + "/2")
            .request()
            .delete();
        assertThat(response.getStatus(), is(403));
    }
    
    @Test
    public void test22_verify_json_response_structure() {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<Student> students = response.readEntity(new GenericType<List<Student>>(){});
        assertThat(students.get(0).getFirstName(), notNullValue());
    }
    
    @Test
    public void test23_user_can_access_programs() {
        Response response = webTarget
            .register(userAuth)
            .path(STUDENT_RESOURCE_NAME + "/program")
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
    }
    
    @Test
    public void test24_admin_can_access_programs() {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME + "/program")
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
    }
    
    @Test
    public void test25_verify_student_has_required_fields() {
        Response response = webTarget
            .register(adminAuth)
            .path(STUDENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<Student> students = response.readEntity(new GenericType<List<Student>>(){});
        Student firstStudent = students.get(0);
        assertThat(firstStudent.getId(), is(not(0)));
        assertThat(firstStudent.getFirstName(), notNullValue());
        assertThat(firstStudent.getLastName(), notNullValue());
    }

}