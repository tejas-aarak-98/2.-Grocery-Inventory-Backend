package com.grocery.inventory.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "stock_logs",
        indexes = @Index(name = "idx_logs_created_at", columnList = "created_at"))
public class StockLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Plain columns (no FK) + name snapshots: history survives item/user deletion. */
    @Column(name = "item_id")
    private Long itemId;

    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_name", nullable = false, length = 100)
    private String userName;

    /** Human-readable signed amount, e.g. "-0.5 kg" or "+2 pkt". */
    @Column(name = "change_amount", nullable = false, length = 50)
    private String changeAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StockAction action;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getChangeAmount() { return changeAmount; }
    public void setChangeAmount(String changeAmount) { this.changeAmount = changeAmount; }
    public StockAction getAction() { return action; }
    public void setAction(StockAction action) { this.action = action; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
