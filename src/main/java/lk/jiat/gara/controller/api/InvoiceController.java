package lk.jiat.gara.controller.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.jiat.gara.dto.InvoiceDTO;
import lk.jiat.gara.service.InvoiceService;
import lk.jiat.gara.util.AppUtil;

@Path("/invoice")
public class InvoiceController {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadInvoice(@QueryParam("orderId") String orderId) {

        if (orderId == null || orderId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid orderId")
                    .build();
        }

        try {
            InvoiceService service = new InvoiceService();
            InvoiceDTO invoice = service.loadInvoice(orderId);
            return Response.ok(AppUtil.GSON.toJson(invoice)).build();

        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }
}