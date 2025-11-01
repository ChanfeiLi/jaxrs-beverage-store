package de.uniba.dsg.jaxrs.resources;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;
import java.util.logging.Logger;

@Path("swagger-ui")
public class SwaggerUI {
    private static final Logger LOGGER = Logger.getLogger(SwaggerUI.class.getName());

    @Context
    private UriInfo uriInfo;

    @GET
    public Response redirectToSwaggerUIIndex() {
        LOGGER.info("Swagger UI index requested for DB-Handler. Not serving full UI for internal service.");
        return Response.ok("DB-Handler Swagger UI endpoint. Access /openapi.json for spec.").build();
    }

    @GET
    @Path("{file}")
    public Response showSwaggerUI(@PathParam("file") String file) {
        LOGGER.info("Swagger UI static file requested: " + file);
        return Response.status(Response.Status.NOT_FOUND).entity("Swagger UI static files not served by DB-Handler.").build();
    }
}