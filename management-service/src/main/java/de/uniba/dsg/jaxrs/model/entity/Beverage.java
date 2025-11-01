package de.uniba.dsg.jaxrs.model.entity;

import com.fasterxml.jackson.annotation.JsonSubTypes; // ADD THIS IMPORT
import com.fasterxml.jackson.annotation.JsonTypeInfo; // ADD THIS IMPORT


@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME, // Use the logical name of the type
    include = JsonTypeInfo.As.PROPERTY, // Include type info as a regular property
    property = "beverageType" // The name of the property that holds the type information
)
@JsonSubTypes({ // Map type names to concrete classes
    @JsonSubTypes.Type(value = Bottle.class, name = "BOTTLE"), // If beverageType is "BOTTLE", use Bottle.class
    @JsonSubTypes.Type(value = Crate.class, name = "CRATE")    // If beverageType is "CRATE", use Crate.class
})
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