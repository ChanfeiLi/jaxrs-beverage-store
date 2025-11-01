package de.uniba.dsg.jaxrs.resources;

import de.uniba.dsg.jaxrs.api.Link; 
import de.uniba.dsg.jaxrs.model.dto.BeverageDTO; 
import de.uniba.dsg.jaxrs.model.dto.BottleDTO; 
import de.uniba.dsg.jaxrs.model.dto.CrateDTO;   
import de.uniba.dsg.jaxrs.model.entity.Beverage;
import de.uniba.dsg.jaxrs.model.entity.Bottle;
import de.uniba.dsg.jaxrs.model.entity.Crate;
import de.uniba.dsg.jaxrs.model.error.ErrorMessage;
import de.uniba.dsg.jaxrs.model.error.ErrorType;
import de.uniba.dsg.jaxrs.service.ManagementService; 

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.net.URI;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Path("/management/beverages") 
@Produces(MediaType.APPLICATION_JSON) 
@Consumes(MediaType.APPLICATION_JSON) 
public class ManagementBeverageResource {

    private static final Logger LOGGER = Logger.getLogger(ManagementBeverageResource.class.getName());
    private final ManagementService managementService; // Instance of ManagementService

    @Context
    private UriInfo uriInfo; // Inject UriInfo for dynamic link building

    public ManagementBeverageResource() {
        this.managementService = ManagementService.getInstance();
        LOGGER.info("ManagementBeverageResource initialized.");
    }

    // --- Helper for adding common HATEOAS links ---
    private BeverageDTO addCommonLinks(BeverageDTO dto, Class<?> resourceClass) {
        // Self link
        URI selfUri = uriInfo.getBaseUriBuilder()
                .path(resourceClass)
                .path(Integer.toString(dto.getId()))
                .build();
        dto.addLink(selfUri.toString(), "self");

        // Collection link (link to /management/beverages)
        URI collectionUri = uriInfo.getBaseUriBuilder()
                .path(resourceClass)
                .build();
        dto.addLink(collectionUri.toString(), "collection");

        // Link to update (PUT)
        dto.addLink(selfUri.toString(), "update");

        // Link to delete (DELETE)
        dto.addLink(selfUri.toString(), "delete");

        return dto;
    }

    // --- GET Operations (Read) ---

    /**
     * GET all beverages for management view.
     * Path: /management/beverages
     */
    @GET
    public Response getAllBeverages() {
        LOGGER.info("Management: Fetching all beverages.");
        List<Beverage> allBeverages = managementService.getAllBeverages();

        List<BeverageDTO> beverageDTOs = allBeverages.stream()
                .map(beverage -> {
                    BeverageDTO dto = new BeverageDTO(beverage);
                    return addCommonLinks(dto, ManagementBeverageResource.class); // Add HATEOAS links
                })
                .collect(Collectors.toList());

        return Response.ok(beverageDTOs).build();
    }

    /**
     * GET a single beverage by ID for management view.
     * Path: /management/beverages/{id}
     */
    @GET
    @Path("/{id}")
    public Response getBeverageById(@PathParam("id") int id) {
        LOGGER.info("Management: Fetching beverage with ID: " + id);
        Beverage beverage = managementService.getBeverageById(id);

        if (beverage == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Beverage with ID " + id + " not found."))
                    .build();
        }

        BeverageDTO dto = new BeverageDTO(beverage);
        addCommonLinks(dto, ManagementBeverageResource.class); // Add HATEOAS links

        return Response.ok(dto).build();
    }

    // --- POST Operations (Create) ---

    /**
     * POST a new bottle.
     * Path: /management/beverages/bottles
     */
    @POST
    @Path("/bottles")
    public Response addBottle(BottleDTO bottleDto) { // Accept BottleDTO, convert to Bottle entity
        LOGGER.info("Management: Adding new bottle.");
        if (bottleDto == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Request body for bottle is empty or invalid."))
                    .build();
        }

        Bottle newBottle = bottleDto.MapToBottle(); // Convert DTO to entity
        Bottle createdBottle = managementService.addBottle(newBottle);

        if (createdBottle == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to add bottle via DB-Handler."))
                    .build();
        }

        BeverageDTO responseDto = new BeverageDTO(createdBottle); // Convert back to DTO for response
        addCommonLinks(responseDto, ManagementBeverageResource.class); // Add HATEOAS links

        URI createdUri = uriInfo.getBaseUriBuilder()
                .path(ManagementBeverageResource.class)
                .path(Integer.toString(createdBottle.getId()))
                .build();

        return Response.created(createdUri) // 201 Created
                .entity(responseDto)
                .build();
    }

    /**
     * POST a new crate.
     * Path: /management/beverages/crates
     */
    @POST
    @Path("/crates")
    public Response addCrate(CrateDTO crateDto) { // Accept CrateDTO, convert to Crate entity
        LOGGER.info("Management: Adding new crate.");
        if (crateDto == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Request body for crate is empty or invalid."))
                    .build();
        }

        Crate newCrate = crateDto.MapToCrate(); // Convert DTO to entity
 
        Crate createdCrate = managementService.addCrate(newCrate);

        if (createdCrate == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to add crate via DB-Handler."))
                    .build();
        }

        BeverageDTO responseDto = new BeverageDTO(createdCrate); // Convert back to DTO for response
        addCommonLinks(responseDto, ManagementBeverageResource.class); // Add HATEOAS links

        URI createdUri = uriInfo.getBaseUriBuilder()
                .path(ManagementBeverageResource.class)
                .path(Integer.toString(createdCrate.getId()))
                .build();

        return Response.created(createdUri) // 201 Created
                .entity(responseDto)
                .build();
    }

    // --- PUT Operations (Update) ---

    /**
     * PUT (update) an existing bottle.
     * Path: /management/beverages/bottles/{id}
     */
    @PUT
    @Path("/bottles/{id}")
    public Response updateBottle(@PathParam("id") int id, BottleDTO bottleDto) {
        LOGGER.info("Management: Updating bottle with ID: " + id);
        if (bottleDto == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Request body for bottle update is empty or invalid."))
                    .build();
        }

        Bottle updatedBottleEntity = bottleDto.MapToBottle();
        Bottle result = managementService.updateBottle(id, updatedBottleEntity);

        if (result == null) {
            // Check if it was not found
            if (managementService.getBeverageById(id) == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Bottle with ID " + id + " not found for update."))
                        .build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to update bottle via DB-Handler."))
                        .build();
            }
        }

        BeverageDTO responseDto = new BeverageDTO(result);
        addCommonLinks(responseDto, ManagementBeverageResource.class); // Add HATEOAS links
        return Response.ok(responseDto).build(); // 200 OK
    }

    /**
     * PUT (update) an existing crate.
     * Path: /management/beverages/crates/{id}
     */
    @PUT
    @Path("/crates/{id}")
    public Response updateCrate(@PathParam("id") int id, CrateDTO crateDto) {
        LOGGER.info("Management: Updating crate with ID: " + id);
        if (crateDto == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Request body for crate update is empty or invalid."))
                    .build();
        }

        Crate updatedCrateEntity = crateDto.MapToCrate();
        Crate result = managementService.updateCrate(id, updatedCrateEntity);

        if (result == null) {
            if (managementService.getBeverageById(id) == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Crate with ID " + id + " not found for update."))
                        .build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to update crate via DB-Handler."))
                        .build();
            }
        }

        BeverageDTO responseDto = new BeverageDTO(result);
        addCommonLinks(responseDto, ManagementBeverageResource.class); // Add HATEOAS links
        return Response.ok(responseDto).build(); // 200 OK
    }

    // --- DELETE Operations ---

    /**
     * DELETE a bottle.
     * Path: /management/beverages/bottles/{id}
     */
    @DELETE
    @Path("/bottles/{id}")
    public Response deleteBottle(@PathParam("id") int id) {
        LOGGER.info("Management: Deleting bottle with ID: " + id);
        boolean deleted = managementService.deleteBottle(id);

        if (!deleted) {
            // Check if it was not found (most likely scenario for false)
            if (managementService.getBeverageById(id) == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Bottle with ID " + id + " not found for deletion."))
                        .build();
            } else { // It means an internal server error during save
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to delete bottle via DB-Handler."))
                        .build();
            }
        }
        return Response.noContent().build(); // 204 No Content
    }

    /**
     * DELETE a crate.
     * Path: /management/beverages/crates/{id}
     */
    @DELETE
    @Path("/crates/{id}")
    public Response deleteCrate(@PathParam("id") int id) {
        LOGGER.info("Management: Deleting crate with ID: " + id);
        boolean deleted = managementService.deleteCrate(id);

        if (!deleted) {
            if (managementService.getBeverageById(id) == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Crate with ID " + id + " not found for deletion."))
                        .build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to delete crate via DB-Handler."))
                        .build();
            }
        }
        return Response.noContent().build(); // 204 No Content
    }
}