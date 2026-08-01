package com.lawyus.elk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "userId is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotBlank(message = "productName is required")
    @Column(name = "product_name", nullable = false)
    private String productName;

    @NotNull(message = "quantity is required")
    @PositiveOrZero(message = "quantity must be zero or positive")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @NotNull(message = "price is required")
    @DecimalMin(value = "0.00", message = "price must be zero or positive")
    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @NotNull(message = "totalAmount is required")
    @DecimalMin(value = "0.00", message = "totalAmount must be zero or positive")
    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    // Constructors
    public Order() {}

    public Order(Long userId, String productName, Integer quantity, BigDecimal price, BigDecimal totalAmount) {
        this.userId = userId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}