package de.uniba.dsg.jaxrs.model.dto;

/**
 * Author: Chanfei Li
 * Date: 2025-06-20
 */

import de.uniba.dsg.jaxrs.model.entity.BeverageType;
import de.uniba.dsg.jaxrs.model.entity.OrderItem;

public class OrderItemDTO {
    private int beverageId;
    private BeverageType beverageType; // To know if it's a BOTTLE or CRATE
    private int quantity;

    public OrderItemDTO() {
        // Default constructor for Jackson
    }

    public OrderItemDTO(OrderItem orderItem) {
        this.beverageId = orderItem.getBeverage().getId();
        this.beverageType = orderItem.getBeverage().getBeverageType();
        this.quantity = orderItem.getQuantity();
    }

    // Note: MapToOrderItem will require a BeverageService or similar to resolve beverageId to actual Beverage object
    // This mapping will be handled in the service layer that consumes this DTO (e.g., Management Service),
    // not directly in the DB-Handler DTO.
    // For the DB-Handler itself, it will simply store/retrieve the full OrderItem entities.
    public int getBeverageId() {
        return beverageId;
    }

    public void setBeverageId(int beverageId) {
        this.beverageId = beverageId;
    }

    public BeverageType getBeverageType() {
        return beverageType;
    }

    public void setBeverageType(BeverageType beverageType) {
        this.beverageType = beverageType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}