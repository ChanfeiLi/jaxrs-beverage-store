package de.uniba.dsg.jaxrs.model.dto;

import de.uniba.dsg.jaxrs.model.entity.Crate;

public class CrateDTO {
    private int id;
    private BottleDTO bottle; // DTO for the bottle type in the crate
    private int noOfBottles;
    private double price;
    private int inStock;

    public CrateDTO() {
        // Default constructor for Jackson
    }

    public CrateDTO(final Crate crate) {
        this.id = crate.getId();
        this.bottle = new BottleDTO(crate.getBottle()); // Convert entity bottle to DTO bottle
        this.noOfBottles = crate.getNoOfBottles();
        this.price = crate.getPrice();
        this.inStock = crate.getInStock();
    }

    // Method to convert DTO back to Entity
    public Crate MapToCrate() {
        Crate crate = new Crate();
        crate.setId(this.id);
        // Convert DTO bottle back to entity bottle
        crate.setBottle(this.bottle != null ? this.bottle.MapToBottle() : null);
        crate.setNoOfBottles(this.noOfBottles);
        crate.setPrice(this.price);
        crate.setInStock(this.inStock);
        return crate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public BottleDTO getBottle() {
        return bottle;
    }

    public void setBottle(BottleDTO bottle) {
        this.bottle = bottle;
    }

    public int getNoOfBottles() {
        return noOfBottles;
    }

    public void setNoOfBottles(int noOfBottles) {
        this.noOfBottles = noOfBottles;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getInStock() {
        return inStock;
    }

    public void setInStock(int inStock) {
        this.inStock = inStock;
    }
}