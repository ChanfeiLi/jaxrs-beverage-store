package de.uniba.dsg.jaxrs.resources.db;

import de.uniba.dsg.jaxrs.db.file.FileDatabaseManager;
import de.uniba.dsg.jaxrs.model.entity.Beverage;
import de.uniba.dsg.jaxrs.model.entity.Bottle;
import de.uniba.dsg.jaxrs.model.entity.Crate;
import de.uniba.dsg.jaxrs.model.dto.BottleDTO;
import de.uniba.dsg.jaxrs.model.dto.CrateDTO;
import de.uniba.dsg.jaxrs.model.error.ErrorMessage;
import de.uniba.dsg.jaxrs.model.error.ErrorType;

import jakarta.ws.rs.*; 
import jakarta.ws.rs.core.*; 
import java.util.List;
import java.util.logging.Logger;

@Path("db") 
@Produces(MediaType.APPLICATION_JSON) 
@Consumes(MediaType.APPLICATION_JSON) 
public class DbBeverageResource {

    private static final Logger LOGGER = Logger.getLogger(DbBeverageResource.class.getName());
    private final FileDatabaseManager dbManager; // Instance of the FileDatabaseManager

    public DbBeverageResource() {
        this.dbManager = FileDatabaseManager.getInstance(); // Get the singleton instance of the file manager
        LOGGER.info("DbBeverageResource initialized.");
    }

    // --- Bottle Operations ---

    /**
     * GET all bottles.
     * Path: /db/bottles
     */
    @GET
    @Path("/bottles")
    public Response getBottles() {
        LOGGER.info("DB-Handler: Fetching all bottles.");
        List<Bottle> bottles = dbManager.getAllBottles();
        return Response.ok(bottles).build(); // Return 200 OK with list of bottles
    }

    /**
     * GET a bottle by ID.
     * Path: /db/bottles/{id}
     */
    @GET
    @Path("/bottles/{id}")
    public Response getBottle(@PathParam("id") int id) {
        LOGGER.info("DB-Handler: Fetching bottle with ID: " + id);
        Bottle bottle = dbManager.getBottleById(id);
        if (bottle == null) {
            return Response.status(Response.Status.NOT_FOUND) // 404 Not Found
                    .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Bottle with ID " + id + " not found."))
                    .build();
        }
        return Response.ok(bottle).build(); // 200 OK
    }

    /**
     * POST a new bottle.
     * Path: /db/bottles
     */
    @POST
    @Path("/bottles")
    public Response addBottle(Bottle bottle) {
        LOGGER.info("DB-Handler: Adding new bottle.");
        if (bottle == null) {
            return Response.status(Response.Status.BAD_REQUEST) // 400 Bad Request
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Request body is empty or invalid."))
                    .build();
        }
        Bottle createdBottle = dbManager.addBottle(bottle);
        if (createdBottle == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR) // 500 Internal Server Error
                    .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to add bottle, possibly due to file I/O error."))
                    .build();
        }
        return Response.status(Response.Status.CREATED) // 201 Created
                .entity(createdBottle)
                .build();
    }

    /**
     * PUT (update) an existing bottle.
     * Path: /db/bottles/{id}
     */
    @PUT
    @Path("/bottles/{id}")
    public Response updateBottle(@PathParam("id") int id, Bottle updatedBottle) {
        LOGGER.info("DB-Handler: Updating bottle with ID: " + id);
        if (updatedBottle == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Request body is empty or invalid."))
                    .build();
        }
        Bottle result = dbManager.updateBottle(id, updatedBottle);
        if (result == null) {
        
            if (dbManager.getBottleById(id) == null) { // Check if it was not found
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Bottle with ID " + id + " not found for update."))
                        .build();
            } else { 
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to update bottle, possibly due to file I/O error."))
                        .build();
            }
        }
        return Response.ok(result).build(); // 200 OK
    }

    /**
     * DELETE a bottle by ID.
     * Path: /db/bottles/{id}
     */
    @DELETE
    @Path("/bottles/{id}")
    public Response deleteBottle(@PathParam("id") int id) {
        LOGGER.info("DB-Handler: Deleting bottle with ID: " + id);
        boolean deleted = dbManager.deleteBottle(id);
        if (!deleted) {
          
            if (dbManager.getBottleById(id) == null) { // Check if it was not found (most likely scenario for false)
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Bottle with ID " + id + " not found for deletion."))
                        .build();
            } else { 
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to delete bottle, possibly due to file I/O error."))
                        .build();
            }
        }
        return Response.noContent().build(); // 204 No Content
    }

    // --- Crate Operations ---

    /**
     * GET all crates.
     * Path: /db/crates
     */
    @GET
    @Path("/crates")
    public Response getCrates() {
        LOGGER.info("DB-Handler: Fetching all crates.");
        List<Crate> crates = dbManager.getAllCrates();
        return Response.ok(crates).build(); // Return 200 OK
    }

    /**
     * GET a crate by ID.
     * Path: /db/crates/{id}
     */
    @GET
    @Path("/crates/{id}")
    public Response getCrate(@PathParam("id") int id) {
        LOGGER.info("DB-Handler: Fetching crate with ID: " + id);
        Crate crate = dbManager.getCrateById(id);
        if (crate == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Crate with ID " + id + " not found."))
                    .build();
        }
        return Response.ok(crate).build();
    }

    /**
     * POST a new crate.
     * Path: /db/crates
     */
    @POST
    @Path("/crates")
    public Response addCrate(Crate crate) {
        LOGGER.info("DB-Handler: Adding new crate.");
        if (crate == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Request body is empty or invalid."))
                    .build();
        }
        // Before adding a crate, ensure the bottle it contains exists in our database
        if (crate.getBottle() == null || dbManager.getBottleById(crate.getBottle().getId()) == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Crate must contain an existing bottle type."))
                    .build();
        }

        Crate createdCrate = dbManager.addCrate(crate);
        if (createdCrate == null) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to add crate, possibly due to file I/O error."))
                    .build();
        }
        return Response.status(Response.Status.CREATED)
                .entity(createdCrate)
                .build();
    }

    /**
     * PUT (update) an existing crate.
     * Path: /db/crates/{id}
     */
    @PUT
    @Path("/crates/{id}")
    public Response updateCrate(@PathParam("id") int id, Crate updatedCrate) {
        LOGGER.info("DB-Handler: Updating crate with ID: " + id);
        if (updatedCrate == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Request body is empty or invalid."))
                    .build();
        }
       
        if (updatedCrate.getBottle() != null && dbManager.getBottleById(updatedCrate.getBottle().getId()) == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "Updated crate must contain an existing bottle type."))
                    .build();
        }

        Crate result = dbManager.updateCrate(id, updatedCrate);
        if (result == null) {
            if (dbManager.getCrateById(id) == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Crate with ID " + id + " not found for update."))
                        .build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to update crate, possibly due to file I/O error."))
                        .build();
            }
        }
        return Response.ok(result).build();
    }

    /**
     * DELETE a crate by ID.
     * Path: /db/crates/{id}
     */
    @DELETE
    @Path("/crates/{id}")
    public Response deleteCrate(@PathParam("id") int id) {
        LOGGER.info("DB-Handler: Deleting crate with ID: " + id);
        boolean deleted = dbManager.deleteCrate(id);
        if (!deleted) {
            if (dbManager.getCrateById(id) == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Crate with ID " + id + " not found for deletion."))
                        .build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ErrorMessage(ErrorType.SERVER_ERROR, "Failed to delete crate, possibly due to file I/O error."))
                        .build();
            }
        }
        return Response.noContent().build(); // 204 No Content
    }

    // --- General Beverage Operations (for retrieving any beverage type) ---
    /**
     * GET a generic beverage (bottle or crate) by ID.
     * Path: /db/beverages/{id}
     * This endpoint is useful for other services that need to fetch a beverage without knowing its specific type.
     */
    @GET
    @Path("/beverages/{id}")
    public Response getBeverage(@PathParam("id") int id) {
        LOGGER.info("DB-Handler: Fetching beverage with ID: " + id);
        Beverage beverage = dbManager.getBeverageById(id);
        if (beverage == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Beverage with ID " + id + " not found."))
                    .build();
        }
        return Response.ok(beverage).build();
    }
}