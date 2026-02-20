package com.fiyina.expertshadow.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
public class JobDay {
    @Id
    private Long id;

    @ManyToOne
    @JoinColumn(name = "listing_id")
    private Listing listing;

    private LocalDate date;

    private String description;

    private Integer availableSpots;

    private BigDecimal price;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobDayStatus status = JobDayStatus.OPEN;

    @OneToMany(mappedBy = "jobDay", cascade = CascadeType.ALL)
    private List<Booking> bookings = new ArrayList<>();

    public int remainingSpots(){
        long taken = bookings.stream()
                .filter( b -> b.getStatus() != BookingStatus.CANCELLED)
                .count();
        return availableSpots - (int) taken;
    }

    public boolean isFull(){
        return remainingSpots() <= 0;
    }

    public enum JobDayStatus {
        OPEN,       // accepting booking requests
        CANCELLED,  // expert cancelled the whole day
        COMPLETED   // the day has passed
    }
}
