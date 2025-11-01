package de.uniba.dsg.jaxrs.model.entity;


public interface Beverage {
    int getId();
    void setId(int id);

    double getPrice();
    void setPrice(double price);

    int getInStock();
    void setInStock(int inStock);

    String getName();
    void setName(String name);

    BeverageType getBeverageType();
    void setBeverageType(BeverageType beverageType);
}