package de.uniba.dsg.jaxrs.clients;
import org.glassfish.jersey.jackson.JacksonFeature;
import de.uniba.dsg.jaxrs.model.entity.Bottle;
import de.uniba.dsg.jaxrs.model.entity.Crate;
import de.uniba.dsg.jaxrs.model.entity.Beverage;
import de.uniba.dsg.jaxrs.model.error.ErrorMessage;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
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

    // Private constructor for Singleton pattern
    private DbClient(String baseUri) {
        Client client = ClientBuilder.newClient(); 
        client.register(JacksonFeature.class);
        this.dbHandlerTarget = client.target(baseUri); // Set the base URI for the client
        LOGGER.info("DbClient initialized with base URI: " + baseUri);
    }

    /**
     * Initializes the DbClient singleton.
     * @param baseUri The base URI of the DB-Handler service (e.g., "http://db:9999/v1").
     */
    public static synchronized void initialize(String baseUri) {
        if (instance == null) {
            instance = new DbClient(baseUri);
        } else {
            LOGGER.warning("DbClient already initialized. Ignoring subsequent initialization call.");
        }
    }

    public static DbClient getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DbClient has not been initialized. Call initialize() first.");
        }
        return instance;
    }

    // --- Client methods to interact with DB-Handler's /db/bottles endpoint ---

    public List<Bottle> getBottles() {
        try {
            Response response = dbHandlerTarget.path("db/bottles") // Target: http://db:9999/v1/db/bottles
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                // Use GenericType for List<Bottle> deserialization
                List<Bottle> bottles = response.readEntity(new GenericType<List<Bottle>>() {});
                return bottles;
            } else {
                LOGGER.warning("Failed to fetch bottles from DB-Handler. Status: " + response.getStatus());
                // Optionally log error message from DB-Handler if available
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

    // --- Client methods to interact with DB-Handler's /db/crates endpoint ---

    public List<Crate> getCrates() {
        try {
            Response response = dbHandlerTarget.path("db/crates") // Target: http://db:9999/v1/db/crates
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                List<Crate> crates = response.readEntity(new GenericType<List<Crate>>() {});
                return crates;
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

    // --- Client method to interact with DB-Handler's /db/beverages/{id} endpoint ---

    public Beverage getBeverageById(int id) {
        try {
            Response response = dbHandlerTarget.path("db/beverages").path(String.valueOf(id)) // Target: http://db:9999/v1/db/beverages/{id}
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if (response.getStatus() == Response.Status.OK.getStatusCode()) { // Check for 200 OK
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
}