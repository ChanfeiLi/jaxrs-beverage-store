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

public class BeverageService {

    private static final Logger LOGGER = Logger.getLogger(BeverageService.class.getName());
    private static BeverageService instance;
    private final DbClient dbClient; 

    // Private constructor for Singleton pattern
    private BeverageService() {
        // Get the singleton instance of DbClient.
        this.dbClient = DbClient.getInstance();
        LOGGER.info("BeverageService initialized.");
    }

    public static synchronized BeverageService getInstance() {
        if (instance == null) {
            instance = new BeverageService();
        }
        return instance;
    }

    /**
     * Retrieves all beverages (bottles and crates) and applies optional filters.
     * @param minPrice Optional minimum price.
     * @param maxPrice Optional maximum price.
     * @param type Optional beverage type (BOTTLE or CRATE).
     * @return A list of filtered Beverage objects.
     */
    public List<Beverage> getFilteredBeverages(Double minPrice, Double maxPrice, BeverageType type) {
        LOGGER.info("Fetching all beverages from DB-Handler and applying filters.");

        List<Beverage> allBeverages = new ArrayList<>();
        allBeverages.addAll(dbClient.getBottles()); // Get all bottles from DB-Handler
        allBeverages.addAll(dbClient.getCrates());  // Get all crates from DB-Handler

        // Apply filters using Java Streams
        return allBeverages.stream()
                .filter(beverage -> {
                    boolean matchesMinPrice = minPrice == null || beverage.getPrice() >= minPrice;
                    boolean matchesMaxPrice = maxPrice == null || beverage.getPrice() <= maxPrice;
                    boolean matchesType = type == null || beverage.getBeverageType() == type;
                    return matchesMinPrice && matchesMaxPrice && matchesType;
                })
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single beverage by its ID.
     * Used by other services or for specific item retrieval.
     * @param id The ID of the beverage.
     * @return The Beverage object if found, null otherwise.
     */
    public Beverage getBeverageById(int id) {
        LOGGER.info("Fetching beverage with ID " + id + " from DB-Handler.");
        return dbClient.getBeverageById(id);
    }


}