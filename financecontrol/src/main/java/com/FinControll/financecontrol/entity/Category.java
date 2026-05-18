package com.FinControll.financecontrol.entity;

import com.FinControll.financecontrol.enums.TransactionType;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "categories")
@SQLRestriction("active = true")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Column(nullable = false)
    private Boolean active = true; 

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Category() {
    }

    public Category(Long id, String name, TransactionType type, Boolean active, User user) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.active = active;
        this.user = user;
    }

    @PrePersist
    public void prePersist() {
        if (this.active == null) {
            this.active = true;
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public TransactionType getType() { return type; }
    public Boolean getActive() { return active; }
    public User getUser() { return user; }


    public void setName(String name) { this.name = name; }
    public void setType(TransactionType type) { this.type = type; }
    public void setActive(Boolean active) { this.active = active; }
    public void setUser(User user) { this.user = user; }
}