package lk.jiat.gara.controller.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.jiat.gara.service.CityService;
import lk.jiat.gara.service.ContentService;

@Path("/data")
public class ContentController {
    @Path("/cities")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadCities() {
        String loadAllCities = new CityService().loadAllCities();
        return Response.ok().entity(loadAllCities).build();
    }

    @Path("/categories")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadCategories() {
        String responseJson = new ContentService().loadCategoryDetails();
        return Response.ok().entity(responseJson).build();
    }

    @Path("/metaltype")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadMetalTypes() {
        String responseJson = new ContentService().loadMetalType();
        return Response.ok().entity(responseJson).build();
    }

    @Path("/karat")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadKarat() {
        String responseJson = new ContentService().loadKarat();
        return Response.ok().entity(responseJson).build();
    }

    @Path("/stonetype")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadStoneTypes() {
        String responseJson = new ContentService().loadStoneType();
        return Response.ok().entity(responseJson).build();
    }

    @Path("/condition")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadCondition() {
        String responseJson = new ContentService().loadConditions();
        return Response.ok().entity(responseJson).build();
    }

    @Path("/statuses")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadStatuses() {
        String responseJson = new ContentService().loadOrderStatuses();
        return Response.ok().entity(responseJson).build();
    }

    @Path("/{categoryId}/types")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadModels(@PathParam("categoryId") int id) {
        String responseJson = new ContentService().loadTypeDetails(id);
        return Response.ok().entity(responseJson).build();
    }

}
