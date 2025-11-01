package de.uniba.dsg.jaxrs.service;

import de.uniba.dsg.jaxrs.clients.DbClient; 
import de.uniba.dsg.jaxrs.model.entity.Beverage;
import de.uniba.dsg.jaxrs.model.entity.Bottle;
import de.uniba.dsg.jaxrs.model.entity.Crate;
import de.uniba.dsg.jaxrs.model.entity.BeverageType;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class ManagementService {

    private static final Logger LOGGER = Logger.getLogger(ManagementService.class.getName());
    private static ManagementService instance;
    private final DbClient dbClient; // Reference to the DbClient for Management

    // Private constructor for Singleton pattern
    private ManagementService() {
        this.dbClient = DbClient.getInstance();
        LOGGER.info("ManagementService initialized.");
    }

    public static synchronized ManagementService getInstance() {
        if (instance == null) {
            instance = new ManagementService();
        }
        return instance;
    }

    // --- Read Operations ---

    /**
     * Retrieves all beverages (bottles and crates) from the DB-Handler.
     * For management view, we don't necessarily filter by default.
     * @return A list of all Beverage objects.
     */
    public List<Beverage> getAllBeverages() {
        LOGGER.info("Fetching all beverages for management view from DB-Handler.");

        List<Beverage> allBeverages = new ArrayList<>();
        allBeverages.addAll(dbClient.getBottles());
        allBeverages.addAll(dbClient.getCrates());
        return allBeverages;
    }

    /**
     * Retrieves a single beverage by its ID.
     * @param id The ID of the beverage.
     * @return The Beverage object if found, null otherwise.
     */
    public Beverage getBeverageById(int id) {
        LOGGER.info("Fetching beverage with ID " + id + " for management view from DB-Handler.");
        return dbClient.getBeverageById(id);
    }

    // --- Create Operations ---

    /**
     * Adds a new bottle via the DB-Handler.
     * @param bottle The bottle object to add.
     * @return The created Bottle object with its new ID, or null if creation failed.
     */
    public Bottle addBottle(Bottle bottle) {
        LOGGER.info("Attempting to add new bottle via DB-Handler: " + bottle.getName());
        return dbClient.addBottle(bottle);
    }

    /**
     * Adds a new crate via the DB-Handler.
     * @param crate The crate object to add.
     * @return The created Crate object with its new ID, or null if creation failed.
     */
    public Crate addCrate(Crate crate) {
        LOGGER.info("Attempting to add new crate via DB-Handler: " + crate.getName());
        return dbClient.addCrate(crate);
    }

    // --- Update Operations ---

    /**
     * Updates an existing bottle via the DB-Handler.
     * @param id The ID of the bottle to update.
     * @param updatedBottle The updated bottle object.
     * @return The updated Bottle object, or null if update failed (e.g., not found).
     */
    public Bottle updateBottle(int id, Bottle updatedBottle) {
        LOGGER.info("Attempting to update bottle with ID " + id + " via DB-Handler.");
        return dbClient.updateBottle(id, updatedBottle);
    }

    /**
     * Updates an existing crate via the DB-Handler.
     * @param id The ID of the crate to update.
     * @param updatedCrate The updated crate object.
     * @return The updated Crate object, or null if update failed (e.g., not found).
     */
    public Crate updateCrate(int id, Crate updatedCrate) {
        LOGGER.info("Attempting to update crate with ID " + id + " via DB-Handler.");
        return dbClient.updateCrate(id, updatedCrate);
    }

    // --- Delete Operations ---

    /**
     * Deletes a bottle via the DB-Handler.
     * @param id The ID of the bottle to delete.
     * @return True if deletion was successful, false otherwise.
     */
    public boolean deleteBottle(int id) {
        LOGGER.info("Attempting to delete bottle with ID " + id + " via DB-Handler.");
        return dbClient.deleteBottle(id);
    }

    /**
     * Deletes a crate via the DB-Handler.
     * @param id The ID of the crate to delete.
     * @return True if deletion was successful, false otherwise.
     */
    public boolean deleteCrate(int id) {
        LOGGER.info("Attempting to delete crate with ID " + id + " via DB-Handler.");
        return dbClient.deleteCrate(id);
    }
}