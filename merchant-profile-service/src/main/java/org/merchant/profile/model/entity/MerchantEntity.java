package org.merchant.profile.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.merchant.profile.model.enums.BusinessType;
import org.merchant.profile.model.enums.MerchantStatus;

import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "merchants")
public class MerchantEntity {

    @Id
    @Column(name="id", nullable=false, updatable=false)
    private UUID id;

    @Column(name="legal_name", nullable=false, length=200)
    private String legalName;

    @Column(name="display_name", nullable=false, length=100)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name="business_type", nullable=false, length=30)
    private BusinessType businessType;

    @Column(name="mcc", nullable=false, length=4)
    private String mcc;

    @Column(name="email", nullable=false, unique=true, length=254)
    private String email;

    @Column(name="phone", nullable=false, length=15)
    private String phone;

    @Column(name = "address_line1", nullable = false, length = 200)
    private String addressLine1;

    @Column(name = "address_line2", length = 200)
    private String addressLine2;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "state", nullable = false, length = 100)
    private String state;

    @Column(name = "postal_code", nullable = false, length = 10)
    private String postalCode;

    @Column(name = "country", nullable = false, length = 2)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MerchantStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected MerchantEntity() {}

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.status == null) {
            this.status = MerchantStatus.PENDING;
        }
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }


}
