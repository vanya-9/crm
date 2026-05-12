package com.shift.crm.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sellers")
@EntityListeners(AuditingEntityListener.class)
public class Seller {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "contact_info", nullable = false)
    private String contactInfo;

    @CreatedDate
    @Column(name = "registration_date", updatable = false)
    private LocalDateTime registrationDate;

    @LastModifiedDate
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "is_deleted")
    private boolean deleted = false;

    @OneToMany(mappedBy = "seller", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Transaction> transactions = new ArrayList<>();
    
    public Seller(){}
    public Seller(String name, String contactInfo){
        this.name = name;
        this.contactInfo = contactInfo;
    }

    public void update(String name, String contactInfo){
        this.name = name;
        this.contactInfo = contactInfo;
    }

    public void markAsDeleted(){this.deleted = true; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getContactInfo() { return contactInfo; }
    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public boolean isDeleted() { return deleted; }
    public List<Transaction> getTransactions() { return transactions; }
}
