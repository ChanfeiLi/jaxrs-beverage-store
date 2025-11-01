package de.uniba.dsg.jaxrs.model.dto;

import de.uniba.dsg.jaxrs.api.HATEOASModel;
import de.uniba.dsg.jaxrs.model.entity.BeverageType;
import de.uniba.dsg.jaxrs.model.entity.Beverage;

// Extend HATEOASModel
public class BeverageDTO extends HATEOASModel {
    private int id;
    private double price;
    private int inStock;
    private BeverageType beverageType;
    public String name;

    public BeverageDTO() {
        super(); // Call the superclass constructor to initialize links
        // Default constructor for Jackson
    }
    public BeverageDTO(Beverage beverage) {
        super(); // Call the superclass constructor
        this.id = beverage.getId();
        this.price = beverage.getPrice();
        this.inStock = beverage.getInStock();
        this.beverageType = beverage.getBeverageType();
        this.name = beverage.getName();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public BeverageType getBeverageType() {
        return beverageType;
    }

    public void setBeverageType(BeverageType beverageType) {
        this.beverageType = beverageType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}