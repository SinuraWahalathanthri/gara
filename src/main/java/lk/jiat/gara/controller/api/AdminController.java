package lk.jiat.gara.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.jiat.gara.dto.AdminDTO;
import lk.jiat.gara.dto.OrderStatusDTO;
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

    @Path("/orders")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllOrders(@Context HttpServletRequest request) {
        String json = new AdminService().getAllOrders(request);
        return Response.ok(json).build();
    }

    @Path("/orders/{orderId}/status")
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateOrderStatus(@PathParam("orderId") int orderId, String jsonData, @Context HttpServletRequest request) {
        OrderStatusDTO orderStatusDTO = AppUtil.GSON.fromJson(jsonData, OrderStatusDTO.class);
        String responseJson = new AdminService().updateOrderStatus(orderId, orderStatusDTO.getStatus(), request);
        return Response.ok().entity(responseJson).build();
    }

}
