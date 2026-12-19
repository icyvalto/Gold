package com.gold.model;

import jakarta.persistence.*;

/** One row per (user, item type) with how many of that item the user owns. */
@Entity
@Table(name = "inventory_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "type"}))
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemType type;

    @Column(nullable = false)
    private int quantity;

    protected InventoryItem() { }

    public InventoryItem(User user, ItemType type) {
        this.user = user;
        this.type = type;
        this.quantity = 0;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public ItemType getType() { return type; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
