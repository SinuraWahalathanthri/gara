package lk.jiat.gara.controller.api;

import com.google.gson.JsonObject;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.jiat.gara.dto.ProductDTO;
import lk.jiat.gara.entity.Product;
import lk.jiat.gara.service.FileUploadService;
import lk.jiat.gara.service.ProductService;
import lk.jiat.gara.util.AppUtil;
import org.glassfish.jersey.media.multipart.ContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataParam;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;


@Path("/products")
public class ProductController {

    @Path("/{productId}/upload-images")
    @PUT
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadProductImages(
            @PathParam("productId") int productId,
            @FormDataParam("images[]") FormDataBodyPart formDataBodyPart,
            @Context ServletContext context) {
        List<FileUploadService.FileItem> fileItems = new ArrayList<>();
        FileUploadService fileUploadService = new FileUploadService(context);
        ProductService productService = new ProductService();
        Product product = productService.getProductById(productId);

        formDataBodyPart.getParent().getBodyParts().forEach(bodyPart -> {
            InputStream inputStream = bodyPart.getEntityAs(InputStream.class);
            ContentDisposition contentDisposition = bodyPart.getContentDisposition();
            System.out.println(contentDisposition.getFileName());
            FileUploadService.FileItem fileItem = fileUploadService.uploadFile("product/" + productId, inputStream, contentDisposition);
            fileItems.add(fileItem);
            if (product.getImages() == null) {
                product.setImages(new ArrayList<>());
            }

            product.getImages().add(fileItem.getUrl());

        });
        String responseJson = productService.updateProduct(product);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/save-product")
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response saveProduct(@FormDataParam("product") String productJson, @Context HttpServletRequest request) {
        ProductDTO productDTO = AppUtil.GSON.fromJson(productJson, ProductDTO.class);
        String responseJson = new ProductService().addNewProduct(productDTO, request);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/admin/list")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadAllProductsForAdmins(@Context HttpServletRequest request) {

        if (request.getSession(false) == null ||
                request.getSession(false).getAttribute("admin") == null) {

            JsonObject obj = new JsonObject();
            obj.addProperty("status", false);
            obj.addProperty("message", "Unauthorized");
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(AppUtil.GSON.toJson(obj))
                    .build();
        }

        String responseJson = new ProductService().loadAllProductsForAdmin();
        return Response.ok().entity(responseJson).build();
    }
    @Path("/admin/{id}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadProductForEdit(@PathParam("id") int id, @Context HttpServletRequest request) {

        if (request.getSession(false) == null ||
                request.getSession(false).getAttribute("admin") == null) {

            JsonObject obj = new JsonObject();
            obj.addProperty("status", false);
            obj.addProperty("message", "Unauthorized");
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(AppUtil.GSON.toJson(obj))
                    .build();
        }

        String responseJson = new ProductService().loadProductForEdit(id);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/{id}")
    @PUT
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateProduct(@PathParam("id") int id, @FormDataParam("product") String productJson, @Context HttpServletRequest request) {
        ProductDTO productDTO = AppUtil.GSON.fromJson(productJson, ProductDTO.class);
        String responseJson = new ProductService().updateProductDetails(id, productDTO, request);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/{id}")
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteProduct(@PathParam("id") int id, @Context HttpServletRequest request) {
        String responseJson = new ProductService().deleteProduct(id, request);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/public/list")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadAllProductsForUsers() {

        String responseJson = new ProductService().loadAllProductsForUsers();
        return Response.ok().entity(responseJson).build();
    }
    @Path("/public/{id}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadSingleProduct(@PathParam("id") int id) {
        String responseJson = new ProductService().loadSingleProduct(id);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/public/search")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response searchProducts(@QueryParam("q") String query) {
        String responseJson = new ProductService().searchProductsByTitle(query);
        return Response.ok(responseJson).build();
    }

    @Path("/public/advanced-search")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response advancedSearch(
            @QueryParam("q") String q,
            @QueryParam("categoryId") Integer categoryId,
            @QueryParam("metalTypeId") Integer metalTypeId,
            @QueryParam("stoneTypeId") Integer stoneTypeId,
            @QueryParam("karatId") Integer karatId,
            @QueryParam("minPrice") Double minPrice,
            @QueryParam("maxPrice") Double maxPrice
    ) {
        String json = new ProductService().advancedSearch(
                q, categoryId, metalTypeId, stoneTypeId, karatId, minPrice, maxPrice
        );
        return Response.ok(json).build();
    }

}
