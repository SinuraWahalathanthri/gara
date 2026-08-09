package lk.jiat.gara.controller.api;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import lk.jiat.gara.service.OrderService;
import lk.jiat.gara.util.Env;
import lk.jiat.gara.util.PayHereUtil;

import java.net.URI;

@Path("/payments")
public class PaymentGatewayController {
    @Path("/return")
    @GET
    public Response paymentSuccess(@QueryParam("order_id") String orderId) {

        System.out.println("✅ INVOICE CREATING PART ✅");

        if (orderId == null || orderId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Missing order id")
                    .build();
        }

        return Response.seeOther(
                URI.create(Env.get("app.url") + "/invoice.html?orderId=" + orderId)
        ).build();
    }

    @Path("/cancel")
    @GET
    public Response paymentCancel() {
        System.out.println("cancel");
        return Response.ok().build();
    }

    @Path("/notify")
    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response paymentNotify(MultivaluedMap<String, String> form) {
        String orderId = form.getFirst("order_id");
        String statusCode = form.getFirst("status_code");

        if (!PayHereUtil.validateNotify(form)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("INVALID SIGNATURE").build();
        }

        OrderService orderService = new OrderService();
        if (Integer.parseInt(statusCode) == PayHereUtil.PAYMENT_SUCCESS) {
            orderService.completeOrder(orderId);
        } else {
            orderService.failedOrder(orderId);
        }
        return Response.ok().build();
    }
}
