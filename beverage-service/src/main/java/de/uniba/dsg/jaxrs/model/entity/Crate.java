package de.uniba.dsg.jaxrs.model.entity;

public class Crate implements Beverage{
    private int id;
    private Bottle bottle; // The type of bottle contained in the crate
    private int noOfBottles; // Number of bottles in the crate
    private double price; // Price of the entire crate
    private int inStock; // Number of crates in stock
    private final BeverageType beverageType = BeverageType.CRATE; // Default type

    public Crate(){
        // Default constructor for JAXB/Jackson
    }

    public Crate(int id, Bottle bottle, int noOfBottles, double price, int inStock) {
        this.id = id;
        this.bottle = bottle;
        this.noOfBottles = noOfBottles;
        this.price = price;
        this.inStock = inStock;
    }

    @Override
    public BeverageType getBeverageType() {
        return BeverageType.CRATE;
    }

    @Override
    public void setBeverageType(BeverageType beverageType) {
        // Not setting as it's a final field representing the class type
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public Bottle getBottle() {
        return bottle;
    }

    public void setBottle(Bottle bottle) {
        this.bottle = bottle;
    }

    public int getNoOfBottles() {
        return noOfBottles;
    }

    public void setNoOfBottles(int noOfBottles) {
        this.noOfBottles = noOfBottles;
    }

    @Override
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public int getInStock() {
        return inStock;
    }

    @Override
    public void setInStock(int inStock) {
        this.inStock = inStock;
    }

    @Override
    public String getName() {
        if (this.bottle != null) {
            return this.bottle.getName() + " Crate (" + this.noOfBottles + "x)";
        }
        return "Unknown Crate";
    }

    @Override
    public void setName(String name) {
        // Not directly applicable as name is derived from the bottle in the crate
    }

    @Override
    public String toString() {
        return "Crate{" +
                "id=" + id +
                ", bottle=" + bottle +
                ", noOfBottles=" + noOfBottles +
                ", price=" + price +
                ", inStock=" + inStock +
                '}';
    }
}