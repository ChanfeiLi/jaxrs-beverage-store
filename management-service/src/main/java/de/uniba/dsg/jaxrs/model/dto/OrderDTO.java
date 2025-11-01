package de.uniba.dsg.jaxrs.model.dto;

/**
 * Author: Chanfei Li
 * Date: 2025-06-20
 */

import de.uniba.dsg.jaxrs.model.entity.Order;
import de.uniba.dsg.jaxrs.model.entity.OrderItem;
import de.uniba.dsg.jaxrs.model.entity.OrderStatus;

import java.util.ArrayList;
import java.util.List;

public class OrderDTO {
    private int orderId;
    private List<OrderItemDTO> orderItems; // List of DTOs for order items
    private double price;
    private OrderStatus status;

    public OrderDTO() {
        // Default constructor for Jackson
    }

    public OrderDTO(final Order order) {
        this.orderId = order.getOrderId();
        this.price = order.getPrice();
        this.status = order.getStatus();

        this.orderItems = new ArrayList<>();
        for (OrderItem item : order.getPositions()) {
            this.orderItems.add(new OrderItemDTO(item));
        }
    }

    // Method to convert DTO back to Entity - crucial for receiving order data
    // This will require a mechanism to resolve beverage IDs to actual Beverage objects.
    // In this microservice architecture, the DB-Handler won't have a full BeverageService.
    // Instead, the calling service (e.g., Management Service) will map DTOs to entities
    // by fetching beverage details from the DB-Handler first.
    // So, for DB-Handler, we will simplify this method to not require BeverageService here directly.
    // The DB-Handler will receive full OrderItem entities.
    public Order MapToOrder() { // Removed BeverageService parameter
        Order order = new Order();

        order.setOrderId(this.orderId);
        order.setPrice(this.price);
        order.setStatus(this.status);

        List<OrderItem> items = new ArrayList<>();
        if (this.orderItems != null) {
            // In the DB-Handler, we expect full OrderItem objects including Beverage.
            // This DTO conversion is mainly for external API, so for DB-Handler's
            // internal MapToOrder, we'll assume OrderItems have full Beverage objects
            // if coming from another service, or that it's handling direct persistence.
            // For now, we'll just populate quantity. Beverage resolution will happen
            // in the Management Service or a dedicated layer before calling DB-Handler.
            for (OrderItemDTO dto : this.orderItems) {
                OrderItem item = new OrderItem();
                item.setNumber(0); // Assuming number is internally generated or not critical for persistence at this layer
                item.setQuantity(dto.getQuantity());
                // NOTE: The Beverage object itself cannot be resolved here as the DB-Handler
                // does not have a "BeverageService" for this DTO's purpose.
                // The full Beverage object must be provided by the calling service.
                // For direct DB-Handler persistence, you'd pass full OrderItem objects.
                items.add(item);
            }
        }
        order.setPositions(items);
        return order;
    }


    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }


    @Override
    public String toString() {
        return "OrderDTO{" +
                "orderId=" + orderId +
                ", orderItems=" + orderItems +
                ", price=" + price +
                ", status=" + status +
                '}';
    }
}