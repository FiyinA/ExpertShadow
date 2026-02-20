package com.fiyina.expertshadow.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "listings")
public class Listing {
    @Id
    private Long id;

    private String title;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // What type of experience this is eg Harvest, On Set, Navigation
    @Column(nullable = false)
    private String category;

    // How long the experience lasts in hours
    @Column(nullable = false)
    private Integer durationHours;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer maxGuests;

    private String location;

    @Enumerated(EnumType.STRING)
    private ListingStatus status = ListingStatus.ACTIVE;

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL)
    private List<JobDay> jobDays = new ArrayList<>();

    public enum ListingStatus {
        ACTIVE, INACTIVE, DELETED
    }
}
