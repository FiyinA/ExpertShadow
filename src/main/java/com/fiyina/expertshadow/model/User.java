package com.fiyina.expertshadow.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    private String email;

    private String password;

    private String name;

    private String createAt;

    private String profession;

    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.NOT_APPLIED;

    @Column(nullable = false)
    private Integer durationHours;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Booking> booking;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Listing> listing;

    public boolean isExpert() {
        return verificationStatus == VerificationStatus.VERIFIED;
    }
    public boolean isGuest() {
        return true;
    }

    public enum VerificationStatus {
        NOT_APPLIED,  // just signed up, guest only
        PENDING,      // applied to be an expert, waiting for admin review
        VERIFIED,     // approved, can post listings and job days
        REJECTED      // applied but was not approved
    }
}
