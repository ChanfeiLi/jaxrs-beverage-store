package de.uniba.dsg.jaxrs.model.dto;

import de.uniba.dsg.jaxrs.model.entity.Bottle;



public class BottleDTO {
    private int id;
    private String name;
    private double price;
    private int inStock;
    private double volume = 0.0;
    private boolean isAlcoholic;
    private double volumePercent;
    private String supplier;

    public BottleDTO() {
        // Default constructor for Jackson
    }

    public BottleDTO(final Bottle bottle) {
        this.id = bottle.getId();
        this.name = bottle.getName();
        this.price = bottle.getPrice();
        this.inStock = bottle.getInStock();
        this.volume = bottle.getVolume();
        this.isAlcoholic = bottle.isAlcoholic();
        this.volumePercent = bottle.getVolumePercent();
        this.supplier = bottle.getSupplier();
    }

    // Method to convert DTO back to Entity - useful for creation/updates
    public Bottle MapToBottle() {
        Bottle bottle = new Bottle();
        bottle.setId(this.id);
        bottle.setName(this.name);
        bottle.setPrice(this.price);
        bottle.setInStock(this.inStock);
        bottle.setVolume(this.volume);
        bottle.setAlcoholic(this.isAlcoholic);
        bottle.setVolumePercent(this.volumePercent);
        bottle.setSupplier(this.supplier);
        return bottle;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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


    public double getVolume() { return volume; }
    public void setVolume(double volume) { this.volume = volume; }
    public boolean isAlcoholic() { return isAlcoholic; }
    public void setAlcoholic(boolean alcoholic) { isAlcoholic = alcoholic; }
    public double getVolumePercent() { return volumePercent; }
    public void setVolumePercent(double volumePercent) { this.volumePercent = volumePercent; }
    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }
}