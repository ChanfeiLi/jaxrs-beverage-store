package de.uniba.dsg.jaxrs.clients;
import org.glassfish.jersey.jackson.JacksonFeature;
import de.uniba.dsg.jaxrs.model.entity.Beverage;
import de.uniba.dsg.jaxrs.model.entity.Bottle;
import de.uniba.dsg.jaxrs.model.entity.Crate;
import de.uniba.dsg.jaxrs.model.error.ErrorMessage;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DbClient {

    private static final Logger LOGGER = Logger.getLogger(DbClient.class.getName());
    private static DbClient instance;
    private final WebTarget dbHandlerTarget;

    private DbClient(String baseUri) {
        Client client = ClientBuilder.newClient();
        client.register(JacksonFeature.class);
        this.dbHandlerTarget = client.target(baseUri);
        LOGGER.info("Management DbClient initialized with base URI: " + baseUri);
    }

    public static synchronized void initialize(String baseUri) {
        if (instance == null) {
            instance = new DbClient(baseUri);
        } else {
            LOGGER.warning("Management DbClient already initialized. Ignoring subsequent initialization call.");
        }
    }

    public static DbClient getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Management DbClient has not been initialized. Call initialize() first.");
        }
        return instance;
    }

    // --- GET Operations (Read) ---

    public List<Bottle> getBottles() {
        try {


            Response response = dbHandlerTarget.path("db/bottles")
                    .request(MediaType.APPLICATION_JSON)
                    .get();
            if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                return response.readEntity(new GenericType<List<Bottle>>() {});
            } else {
                LOGGER.warning("Failed to fetch bottles from DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return Collections.emptyList();
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while fetching bottles from DB-Handler: " + e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public List<Crate> getCrates() {
        try {
            Response response = dbHandlerTarget.path("db/crates")
                    .request(MediaType.APPLICATION_JSON)
                    .get();
            if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                return response.readEntity(new GenericType<List<Crate>>() {});
            } else {
                LOGGER.warning("Failed to fetch crates from DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return Collections.emptyList();
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while fetching crates from DB-Handler: " + e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public Beverage getBeverageById(int id) {
        try {
            Response response = dbHandlerTarget.path("db/beverages").path(String.valueOf(id))
                    .request(MediaType.APPLICATION_JSON)
                    .get();
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(Beverage.class);
            } else if (response.getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                LOGGER.info("Beverage with ID " + id + " not found by DB-Handler.");
                return null;
            } else {
                LOGGER.warning("Failed to fetch beverage " + id + " from DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return null;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while fetching beverage " + id + " from DB-Handler: " + e.getMessage(), e);
            return null;
        }
    }

    // --- POST Operations (Create) ---

    public Bottle addBottle(Bottle bottle) {
        try {
            Response response = dbHandlerTarget.path("db/bottles")
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(bottle)); // Send Bottle object as JSON
            if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                return response.readEntity(Bottle.class);
            } else {
                LOGGER.warning("Failed to add bottle to DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return null;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while adding bottle to DB-Handler: " + e.getMessage(), e);
            return null;
        }
    }

    public Crate addCrate(Crate crate) {
        try {
            Response response = dbHandlerTarget.path("db/crates")
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(crate)); // Send Crate object as JSON
            if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                return response.readEntity(Crate.class);
            } else {
                LOGGER.warning("Failed to add crate to DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return null;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while adding crate to DB-Handler: " + e.getMessage(), e);
            return null;
        }
    }

    // --- PUT Operations (Update) ---

    public Bottle updateBottle(int id, Bottle bottle) {
        try {
            Response response = dbHandlerTarget.path("db/bottles").path(String.valueOf(id))
                    .request(MediaType.APPLICATION_JSON)
                    .put(Entity.json(bottle)); // Send Bottle object as JSON for PUT
            if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                return response.readEntity(Bottle.class);
            } else {
                LOGGER.warning("Failed to update bottle " + id + " in DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return null;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while updating bottle " + id + " in DB-Handler: " + e.getMessage(), e);
            return null;
        }
    }

    public Crate updateCrate(int id, Crate crate) {
        try {
            Response response = dbHandlerTarget.path("db/crates").path(String.valueOf(id))
                    .request(MediaType.APPLICATION_JSON)
                    .put(Entity.json(crate)); // Send Crate object as JSON for PUT
            if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                return response.readEntity(Crate.class);
            } else {
                LOGGER.warning("Failed to update crate " + id + " in DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return null;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while updating crate " + id + " in DB-Handler: " + e.getMessage(), e);
            return null;
        }
    }

    // --- DELETE Operations ---

    public boolean deleteBottle(int id) {
        try {
            Response response = dbHandlerTarget.path("db/bottles").path(String.valueOf(id))
                    .request()
                    .delete(); // Send DELETE request
            if (response.getStatus() == Response.Status.NO_CONTENT.getStatusCode()) { // 204 No Content
                return true;
            } else if (response.getStatus() == Response.Status.NOT_FOUND.getStatusCode()) { // 404 Not Found
                LOGGER.info("Bottle with ID " + id + " not found in DB-Handler for deletion.");
                return false;
            } else {
                LOGGER.warning("Failed to delete bottle " + id + " from DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while deleting bottle " + id + " from DB-Handler: " + e.getMessage(), e);
            return false;
        }
    }

    public boolean deleteCrate(int id) {
        try {
            Response response = dbHandlerTarget.path("db/crates").path(String.valueOf(id))
                    .request()
                    .delete(); // Send DELETE request
            if (response.getStatus() == Response.Status.NO_CONTENT.getStatusCode()) {
                return true;
            } else if (response.getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                LOGGER.info("Crate with ID " + id + " not found in DB-Handler for deletion.");
                return false;
            } else {
                LOGGER.warning("Failed to delete crate " + id + " from DB-Handler. Status: " + response.getStatus());
                if (response.hasEntity()) {
                    ErrorMessage error = response.readEntity(ErrorMessage.class);
                    LOGGER.warning("DB-Handler Error: " + error.getMessage());
                }
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception while deleting crate " + id + " from DB-Handler: " + e.getMessage(), e);
            return false;
        }
    }
}