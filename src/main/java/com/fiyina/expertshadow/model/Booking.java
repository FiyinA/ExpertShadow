package com.fiyina.expertshadow.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name= "bookings")
public class Booking {
    @Id
    private Long id;

    private String bookingDate;

    // The specific job day being booked
    @ManyToOne(optional = false)
    @JoinColumn(name = "job_day_id")
    private JobDay jobDay;

    // The user who made this booking acting as a guest
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private BookingStatus status;

    @Column(nullable=false)
    private BigDecimal agreedPrice;

    private String cancellationReason;

    private String guestNote;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;


    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    @OrderBy("changedAt ASC")
    private List<BookingStatusHistory> statusHistory = new ArrayList<>();

    public void addStatusHistory(BookingStatus from, BookingStatus to, String note){
        BookingStatusHistory history = new BookingStatusHistory();
        history.setBooking(this);
        history.setFromStatus(from);
        history.setToStatus(to);
        history.setNote(note);
        history.setChangedAt(LocalDateTime.now());
        statusHistory.add(history);
    }
}
