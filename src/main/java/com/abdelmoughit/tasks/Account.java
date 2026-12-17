package com.abdelmoughit.tasks;
import jakarta.persistence.*;
@Entity
@Table(name="accounts")
class Account {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false, unique=true, length=254) String email;
    @Column(nullable=false) String passwordHash;
    protected Account() {}
    Account(String email, String hash) { this.email=email; this.passwordHash=hash; }
}
