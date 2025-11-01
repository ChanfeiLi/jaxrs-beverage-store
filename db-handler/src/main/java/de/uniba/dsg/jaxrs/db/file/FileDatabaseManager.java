package de.uniba.dsg.jaxrs.db.file;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import de.uniba.dsg.jaxrs.model.entity.Beverage; 
import de.uniba.dsg.jaxrs.model.entity.Bottle;   
import de.uniba.dsg.jaxrs.model.entity.Crate;    

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class FileDatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(FileDatabaseManager.class.getName());
    private static FileDatabaseManager instance;
    private final ObjectMapper objectMapper;

    // File paths for persistence
    private final Path DATA_DIR = Paths.get("data");
    private final Path BOTTLES_FILE = DATA_DIR.resolve("bottles.json");
    private final Path CRATES_FILE = DATA_DIR.resolve("crates.json");
    

    // In-memory caches for faster access and atomic operations
    private final Map<Integer, Bottle> bottles = new ConcurrentHashMap<>();
    private final Map<Integer, Crate> crates = new ConcurrentHashMap<>();


    private final AtomicInteger bottleIdCounter = new AtomicInteger(0);
    private final AtomicInteger crateIdCounter = new AtomicInteger(0);



    private FileDatabaseManager() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        initializeDataFiles();
    }

    public static synchronized FileDatabaseManager getInstance() {
        if (instance == null) {
            instance = new FileDatabaseManager();
        }
        return instance;
    }

    private void initializeDataFiles() {
        try {
            if (!Files.exists(DATA_DIR)) {
                Files.createDirectories(DATA_DIR);
                LOGGER.info("Created data directory: " + DATA_DIR);
            }

            if (Files.exists(BOTTLES_FILE)) {
                loadDataFromFile(BOTTLES_FILE, Bottle.class, bottles);
                LOGGER.info("Loaded " + bottles.size() + " bottles from " + BOTTLES_FILE);
            } else {
                initBottles();
                saveDataToFile(BOTTLES_FILE, new ArrayList<>(bottles.values()));
                LOGGER.info("Initialized default bottles and saved to " + BOTTLES_FILE);
            }

            if (Files.exists(CRATES_FILE)) {
                loadDataFromFile(CRATES_FILE, Crate.class, crates);
                LOGGER.info("Loaded " + crates.size() + " crates from " + CRATES_FILE);
            } else {
                initCrates();
                saveDataToFile(CRATES_FILE, new ArrayList<>(crates.values()));
                LOGGER.info("Initialized default crates and saved to " + CRATES_FILE);
            }

            // Update ID counters based on loaded data
            bottles.values().stream().mapToInt(Beverage::getId).max().ifPresent(bottleIdCounter::set);
            crates.values().stream().mapToInt(Beverage::getId).max().ifPresent(crateIdCounter::set);
           

            LOGGER.info("Initial data loading complete. Next Bottle ID: " + (bottleIdCounter.get() + 1) +
                    ", Next Crate ID: " + (crateIdCounter.get() + 1));
            

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize data files: " + e.getMessage(), e);
            // Fallback to in-memory if file operations fail
            initBottles();
            initCrates();
            
        }
    }

    private <T> void loadDataFromFile(Path filePath, Class<T> clazz, Map<Integer, T> targetMap) throws IOException {
        synchronized (filePath.toString().intern()) {
            List<T> loadedList = objectMapper.readValue(filePath.toFile(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
            targetMap.clear();
            if (loadedList != null) {
                for (T item : loadedList) {
                    if (item instanceof Bottle) {
                        targetMap.put(((Bottle) item).getId(), item);
                    } else if (item instanceof Crate) {
                        targetMap.put(((Crate) item).getId(), item);
                    }
                    
                }
            }
        }
    }

    private <T> void saveDataToFile(Path filePath, List<T> data) throws IOException {
        synchronized (filePath.toString().intern()) {
            objectMapper.writeValue(filePath.toFile(), data);
        }
    }

    // --- Initial Data Population Assignment 1) ---
    private void initBottles() {
        List<Bottle> initialBottles = Arrays.asList(
                new Bottle(1, "Pils", 0.5, true, 4.8, 0.79, "Keesmann", 34),
                new Bottle(2, "Helles", 0.5, true, 4.9, 0.89, "Mahr", 17),
                new Bottle(3, "Boxbeutel", 0.75, true, 12.5, 5.79, "Divino", 11),
                new Bottle(4, "Tequila", 0.7, true, 40.0, 13.79, "Tequila Inc.", 5),
                new Bottle(5, "Gin", 0.5, true, 42.00, 11.79, "Hopfengarten", 3),
                new Bottle(6, "Export Edel", 0.5, true, 4.8, 0.59, "Oettinger", 66),
                new Bottle(7, "Premium Tafelwasser", 0.7, false, 0.0, 4.29, "Franken Brunnen", 12),
                new Bottle(8, "Wasser", 0.5, false, 0.0, 0.29, "Franken Brunnen", 57),
                new Bottle(9, "Spezi", 0.7, false, 0.0, 0.69, "Franken Brunnen", 42),
                new Bottle(10, "Grape Mix", 0.5, false, 0.0, 0.59, "Franken Brunnen", 12),
                new Bottle(11, "Still", 1.0, false, 0.0, 0.66, "Franken Brunnen", 34),
                new Bottle(12, "Cola", 1.5, false, 0.0, 1.79, "CCC", 69),
                new Bottle(13, "Cola Zero", 2.0, false, 0.0, 2.19, "CCC", 12),
                new Bottle(14, "Apple", 0.5, false, 0.0, 1.99, "Juice Factory", 25),
                new Bottle(15, "Orange", 0.5, false, 0.0, 1.99, "Juice Factory", 55),
                new Bottle(16, "Lime", 0.5, false, 0.0, 2.99, "Juice Factory", 8)
        );
        initialBottles.forEach(b -> bottles.put(b.getId(), b));
        bottleIdCounter.set(initialBottles.stream().mapToInt(Beverage::getId).max().orElse(0));
    }

    private void initCrates() {
        // Ensure bottles are available for crates
        if (bottles.isEmpty()) {
            initBottles();
        }
        List<Crate> initialCrates = Arrays.asList(
                new Crate(1, bottles.get(1), 20, 14.99, 3), // Pils
                new Crate(2, bottles.get(2), 20, 15.99, 5), // Helles
                new Crate(3, bottles.get(3), 6, 30.00, 7), // Boxbeutel
                new Crate(4, bottles.get(8), 12, 1.99, 11), // Wasser
                new Crate(5, bottles.get(9), 20, 11.99, 13), // Spezi
                new Crate(6, bottles.get(12), 6, 10.99, 4), // Cola
                new Crate(7, bottles.get(13), 6, 11.99, 5), // Cola Zero
                new Crate(8, bottles.get(14), 20, 35.00, 7), // Apple
                new Crate(9, bottles.get(15), 12, 20.00, 9)  // Orange
        );
        initialCrates.forEach(c -> crates.put(c.getId(), c));
        crateIdCounter.set(initialCrates.stream().mapToInt(Beverage::getId).max().orElse(0));
    }



    // --- CRUD Operations for Bottles ---
    public synchronized List<Bottle> getAllBottles() {
        return new ArrayList<>(bottles.values());
    }

    public synchronized Bottle getBottleById(int id) {
        return bottles.get(id);
    }

    public synchronized Bottle addBottle(Bottle bottle) {
        if (bottle == null) return null;
        int newId = bottleIdCounter.incrementAndGet();
        bottle.setId(newId);
        bottles.put(newId, bottle);
        try {
            saveDataToFile(BOTTLES_FILE, new ArrayList<>(bottles.values()));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save bottles after adding: " + e.getMessage(), e);
            bottles.remove(newId);
            return null;
        }
        return bottle;
    }

    public synchronized Bottle updateBottle(int id, Bottle updatedBottle) {
        if (!bottles.containsKey(id) || updatedBottle == null) {
            return null;
        }
        updatedBottle.setId(id);
        bottles.put(id, updatedBottle);
        try {
            saveDataToFile(BOTTLES_FILE, new ArrayList<>(bottles.values()));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save bottles after updating: " + e.getMessage(), e);
            try {
                loadDataFromFile(BOTTLES_FILE, Bottle.class, bottles);
            } catch (IOException ioException) {
                LOGGER.log(Level.SEVERE, "Failed to reload bottles after update failure: " + ioException.getMessage(), ioException);
            }
            return null;
        }
        return updatedBottle;
    }

    public synchronized boolean deleteBottle(int id) {
        Bottle removed = bottles.remove(id);
        if (removed != null) {
            try {
                saveDataToFile(BOTTLES_FILE, new ArrayList<>(bottles.values()));
                return true;
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Failed to save bottles after deleting: " + e.getMessage(), e);
                bottles.put(id, removed);
                return false;
            }
        }
        return false;
    }

    // --- CRUD Operations for Crates ---
    public synchronized List<Crate> getAllCrates() {
        return new ArrayList<>(crates.values());
    }

    public synchronized Crate getCrateById(int id) {
        return crates.get(id);
    }

    public synchronized Crate addCrate(Crate crate) {
        if (crate == null) return null;
        int newId = crateIdCounter.incrementAndGet();
        crate.setId(newId);
        crates.put(newId, crate);
        try {
            saveDataToFile(CRATES_FILE, new ArrayList<>(crates.values()));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save crates after adding: " + e.getMessage(), e);
            crates.remove(newId);
            return null;
        }
        return crate;
    }

    public synchronized Crate updateCrate(int id, Crate updatedCrate) {
        if (!crates.containsKey(id) || updatedCrate == null) {
            return null;
        }
        updatedCrate.setId(id);
        crates.put(id, updatedCrate);
        try {
            saveDataToFile(CRATES_FILE, new ArrayList<>(crates.values()));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save crates after updating: " + e.getMessage(), e);
            try {
                loadDataFromFile(CRATES_FILE, Crate.class, crates);
            } catch (IOException ioException) {
                LOGGER.log(Level.SEVERE, "Failed to reload crates after update failure: " + ioException.getMessage(), ioException);
            }
            return null;
        }
        return updatedCrate;
    }

    public synchronized boolean deleteCrate(int id) {
        Crate removed = crates.remove(id);
        if (removed != null) {
            try {
                saveDataToFile(CRATES_FILE, new ArrayList<>(crates.values()));
                return true;
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Failed to save crates after deleting: " + e.getMessage(), e);
                crates.put(id, removed);
                return false;
            }
        }
        return false;
    }

    // Removed CRUD Operations for Orders

    // --- Helper for general beverage retrieval (used by services) ---
    public synchronized Beverage getBeverageById(int id) {
        Bottle bottle = bottles.get(id);
        if (bottle != null) {
            return bottle;
        }
        Crate crate = crates.get(id);
        if (crate != null) {
            return crate;
        }
        return null;
    }
}