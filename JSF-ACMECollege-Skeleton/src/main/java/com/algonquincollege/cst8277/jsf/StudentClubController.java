/********************************************************************************************************
 * File:  StudentClubController.java
 * Course Materials CST 8277
 * * @author (original) Mike Norman
 * @author Teddy Yap
 *
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;
import java.net.URI;
import java.util.Iterator;
import java.util.List;

import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.logging.LoggingFeature;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import com.algonquincollege.cst8277.utility.MyConstants;
import com.algonquincollege.cst8277.entity.StudentClub;
import com.algonquincollege.cst8277.rest.resource.MyObjectMapperProvider;

@Named("studentClubController")
@SessionScoped
public class StudentClubController implements Serializable, MyConstants {
    private static final long serialVersionUID = 1L;

    @Inject
    protected FacesContext facesContext;
    @Inject
    protected ExternalContext externalContext;
    @Inject
    protected ServletContext sc;
    @Inject
    protected LoginBean loginBean;

    protected List<StudentClub> listOfStudentClubs;
    protected boolean adding;
    
    // 新增：为了支持前端"Club Membership Registration"功能必须添加的字段
    protected int selectedStudentId;
    protected int selectedClubId;
    
    static URI uri;
    static HttpAuthenticationFeature auth;
    protected Client client;
    protected WebTarget webTarget;

    public StudentClubController() {
        super();
    }
    
    @PostConstruct
    public void initialize() {
        uri = UriBuilder
                .fromUri(APPLICATION_CONTEXT_ROOT + APPLICATION_API_VERSION)
                .scheme(HTTP_SCHEMA)
                .host(HOST)
                .port(PORT)
                .build();
        
        auth = HttpAuthenticationFeature.basic(loginBean.getUsername(), loginBean.getPassword());
        
        client = ClientBuilder.newClient(
                new ClientConfig().register(MyObjectMapperProvider.class).register(new LoggingFeature()));
        
        webTarget = client.target(uri);
        
        loadStudentClubs();
    }

    public List<StudentClub> getStudentClubs() {
        return listOfStudentClubs;
    }
    
    public void setStudentClubs(List<StudentClub> listOfStudentClubs) {
        this.listOfStudentClubs = listOfStudentClubs;
    }
    
    // 新增：Getter/Setter 用于前端下拉菜单绑定
    public int getSelectedStudentId() {
        return selectedStudentId;
    }

    public void setSelectedStudentId(int selectedStudentId) {
        this.selectedStudentId = selectedStudentId;
    }

    public int getSelectedClubId() {
        return selectedClubId;
    }

    public void setSelectedClubId(int selectedClubId) {
        this.selectedClubId = selectedClubId;
    }
    
    public void loadStudentClubs() {
        Response response = webTarget
                .register(auth)
                .path(STUDENTCLUB_RESOURCE_NAME)
                .request()
                .accept(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
                .get();
        
        if (response.getStatus() == 200) {
            listOfStudentClubs = response.readEntity(new GenericType<List<StudentClub>>(){});
        } else {
            System.out.println("Failed to load student clubs. Status: " + response.getStatus());
            String errorBody = response.readEntity(String.class);
            System.out.println("Error response: " + errorBody);
            listOfStudentClubs = new java.util.ArrayList<>();
        }
    }

    public boolean isAdding() {
        return adding;
    }
    
    public void setAdding(boolean adding) {
        this.adding = adding;
    }
    
    public void toggleAdding() {
        setAdding(!isAdding());
    }

    public String editStudentClub(StudentClub studentClub) {
        studentClub.setEditable(true);
        return null;
    }

    public String updateStudentClub(StudentClub studentClub) {
        Response response = webTarget
                .register(auth)
                .path(STUDENTCLUB_RESOURCE_NAME + "/" + studentClub.getId())
                .request()
                .accept(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
                .put(Entity.json(studentClub));
        StudentClub updatedStudentClub = response.readEntity(StudentClub.class);
        updatedStudentClub.setEditable(false);
        int idx = listOfStudentClubs.indexOf(studentClub);
        listOfStudentClubs.remove(idx);
        listOfStudentClubs.add(idx, updatedStudentClub);
        return null;
    }

    public String cancelUpdate(StudentClub studentClub) {
        studentClub.setEditable(false);
        return null;
    }

    public String deleteStudentClub(int studentClubId) {
        Response response = webTarget
                .register(auth)
                .path(STUDENTCLUB_RESOURCE_NAME + "/" + studentClubId)
                .request()
                .accept(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
                .get();
        StudentClub studentClubToBeDeleted = response.readEntity(StudentClub.class);
        if (studentClubToBeDeleted != null) {
            response = webTarget
                    .register(auth)
                    .path(STUDENTCLUB_RESOURCE_NAME + "/" + studentClubToBeDeleted.getId())
                    .request()
                    .accept(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
                    .delete();
            StudentClub deletedStudentClub = response.readEntity(StudentClub.class);
            listOfStudentClubs.remove(deletedStudentClub);
        }
        return null;
    }

    public String addNewStudentClub(StudentClub theNewStudentClub) {
        try {
            // Debug: Print the class type being sent
            System.out.println("Sending StudentClub of type: " + theNewStudentClub.getClass().getName());
            System.out.println("Is Academic: " + theNewStudentClub.getAcademic());
            
            Response response = webTarget
                    .register(auth)
                    .path(STUDENTCLUB_RESOURCE_NAME)
                    .request(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
                    .accept(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
                    .post(Entity.entity(theNewStudentClub, jakarta.ws.rs.core.MediaType.APPLICATION_JSON));
            
            if (response.getStatus() == 200) {
                StudentClub newStudentClub = response.readEntity(StudentClub.class);
                listOfStudentClubs.add(newStudentClub);
            } else {
                System.out.println("Failed to add student club. Status: " + response.getStatus());
                System.out.println("Response media type: " + response.getMediaType());
                String errorBody = response.readEntity(String.class);
                System.out.println("Error response: " + errorBody);
            }
        } catch (Exception e) {
            System.out.println("Exception adding student club: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    // 新增：处理社团成员注册的方法 (对应要求8)
    public String addStudentToClub() {
        if (selectedClubId > 0 && selectedStudentId > 0) {
            // 调用后端的 POST /studentclub/{clubId}/student/{studentId} 接口
            webTarget
                .register(auth)
                .path(STUDENTCLUB_RESOURCE_NAME + "/" + selectedClubId + "/student/" + selectedStudentId)
                .request()
                .post(null);
        }
        return MAIN_PAGE_REDIRECT;
    }

    public String refreshStudentClubForm() {
        // 恢复了原本的 Iterator 逻辑
        Iterator<FacesMessage> facesMessageIterator = facesContext.getMessages();
        while (facesMessageIterator.hasNext()) {
            facesMessageIterator.remove();
        }
        loadStudentClubs();
        return MAIN_PAGE_REDIRECT;
    }
}