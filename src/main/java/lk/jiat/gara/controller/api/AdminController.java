package lk.jiat.gara.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.jiat.gara.dto.AdminDTO;
import lk.jiat.gara.dto.UserDTO;
import lk.jiat.gara.service.AdminService;
import lk.jiat.gara.service.UserService;
import lk.jiat.gara.util.AppUtil;

@Path("/admin")
public class AdminController {

    @Path("/login")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response userLogin(String jsonData, @Context HttpServletRequest request) {
        AdminDTO userDTO = AppUtil.GSON.fromJson(jsonData,AdminDTO.class);
        String responseJson = new AdminService().userLogin(userDTO, request);
        return Response.ok().entity(responseJson).build();
    }


}
