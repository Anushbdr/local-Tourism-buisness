package com.smarttourism.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "favorites",
        uniqueConstraints = @UniqueConstraint(name = "uk_favorites_tourist_business", columnNames = {"tourist_id", "business_id"}),
        indexes = {
                @Index(name = "idx_favorites_tourist", columnList = "tourist_id"),
                @Index(name = "idx_favorites_business", columnList = "business_id")
        })
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tourist_id", nullable = false, foreignKey = @ForeignKey(name = "fk_favorites_tourist"))
    private User tourist;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false, foreignKey = @ForeignKey(name = "fk_favorites_business"))
    private Business business;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getTourist() { return tourist; }
    public void setTourist(User tourist) { this.tourist = tourist; }

    public Business getBusiness() { return business; }
    public void setBusiness(Business business) { this.business = business; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
