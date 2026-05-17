package com.bazaar.models;

/**
 * Category Entity
 * 
 * GRASP PRINCIPLE: Information Expert
 * This class is the Information Expert for commission rates.
 * It knows and manages the commission percentage for each category,
 * encapsulating the knowledge of how different product categories
 * are charged by the platform.
 */
public class Category {
    private Long id;
    private String name;
    private String description;
    private Double commissionRate; // Percentage (e.g., 5.0 means 5%)

    // Constructors
    public Category() {}

    public Category(String name, String description, Double commissionRate) {
        this.name = name;
        this.description = description;
        this.commissionRate = commissionRate;
    }

    /**
     * INFORMATION EXPERT: This method demonstrates the Information Expert principle.
     * The Category knows its own commission rate and can calculate commission
     * for any product price, as it has all the information needed to perform this task.
     * 
     * @param productPrice The price of the product
     * @return The commission amount to be charged
     */
    public Double calculateCommission(Double productPrice) {
        if (productPrice == null || commissionRate == null) {
            return 0.0;
        }
        return (productPrice * commissionRate) / 100.0;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(Double commissionRate) {
        this.commissionRate = commissionRate;
    }

    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the toString() method
     * from the Object class. This demonstrates polymorphism where we provide a
     * specific string representation for Category objects.
     */
    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", commissionRate=" + commissionRate + "%" +
                '}';
    }
}

