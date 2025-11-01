package de.uniba.dsg.jaxrs.model.entity;

public class OrderItem {

    private int number; // An internal item number for this specific order item
    private Beverage beverage; // The actual beverage (bottle or crate) being ordered
    private int quantity; // How many of this beverage are ordered

    public OrderItem()
    {
        // Default constructor for JAXB/Jackson
    }
    public OrderItem(int number, Beverage beverage, int quantity) {
        this.number = number;
        this.beverage = beverage;
        this.quantity = quantity;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public Beverage getBeverage() {
        return beverage;
    }

    public void setBeverage(Beverage beverage) {
        this.beverage = beverage;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "number=" + number +
                ", beverage=" + beverage +
                ", quantity=" + quantity +
                '}';
    }
}