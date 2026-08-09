package lk.jiat.gara.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.jiat.gara.service.OrderService;

@Path("/orders")
public class OrderController {
    private final OrderService orderService = new OrderService();
    @Path("/verify-order")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response verifyOrder(@QueryParam("orderId")String orderId){
        String responseJson = orderService.verifyOrderDetails(orderId);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/all-orders")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadAllOrders(@Context HttpServletRequest request){
        String responseJson = orderService.getAllOrders(request);
        return Response.ok().entity(responseJson).build();
    }
}