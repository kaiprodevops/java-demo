package com.algonquincollege.cst8277.rest.resource;

import static com.algonquincollege.cst8277.utility.MyConstants.ADMIN_ROLE;
import static com.algonquincollege.cst8277.utility.MyConstants.USER_ROLE;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_PATH;

import java.util.List;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.algonquincollege.cst8277.ejb.ACMECollegeService;
import com.algonquincollege.cst8277.entity.StudentClub;

@Path("studentclub")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class StudentClubResource {

    private static final Logger LOG = LogManager.getLogger();

    @EJB
    protected ACMECollegeService service;

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    public Response getStudentClubs() {
        LOG.debug("retrieving all student clubs ...");
        List<StudentClub> studentClubs = service.getAllStudentClubs();
        return Response.ok(studentClubs).build();
    }

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response getStudentClubById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        LOG.debug("try to retrieve specific student club " + id);
        StudentClub studentClub = service.getStudentClubById(id);
        return Response.ok(studentClub).build();
    }

    @POST
    @RolesAllowed({ADMIN_ROLE})
    public Response addStudentClub(StudentClub newStudentClub) {
        StudentClub newStudentClubWithId = service.persistStudentClub(newStudentClub);
        return Response.ok(newStudentClubWithId).build();
    }

    @PUT
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response updateStudentClub(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id, StudentClub studentClubWithUpdates) {
        StudentClub updatedStudentClub = service.updateStudentClubById(id, studentClubWithUpdates);
        return Response.ok(updatedStudentClub).build();
    }
    
    @DELETE
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response deleteStudentClub(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        StudentClub deletedStudentClub = service.deleteStudentClubById(id);
        return Response.ok(deletedStudentClub).build();
    }
    
    // New endpoint for Club Membership Registration form
    @POST
    @RolesAllowed({ADMIN_ROLE})
    @Path("{clubId}/student/{studentId}")
    public Response addStudentToClub(@PathParam("clubId") int clubId, @PathParam("studentId") int studentId) {
        LOG.debug("adding student " + studentId + " to club " + clubId);
        StudentClub studentClub = service.saveStudentClubRelationship(studentId, clubId);
        return Response.ok(studentClub).build();
    }
}