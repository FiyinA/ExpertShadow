package com.fiyina.expertshadow.controller;

import com.fiyina.expertshadow.DTO.Request.CreateBookingRequest;
import com.fiyina.expertshadow.DTO.Request.UpdateBookingStatusRequest;
import com.fiyina.expertshadow.model.Booking;
import com.fiyina.expertshadow.model.BookingStatus;
import com.fiyina.expertshadow.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // POST /api/bookings
    // Guest requests a booking on a specific job day
    @PostMapping
    public ResponseEntity<Booking> create(@RequestBody @Valid CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    // GET /api/bookings/{id}
    // Get a single booking
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.findById(id));
    }

    // GET /api/bookings/user/{userId}
    // Get all bookings made by a specific user as a guest
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.findByUser(userId));
    }

    // GET /api/bookings/job-day/{jobDayId}
    // Get all bookings on a specific job day - expert uses this
    @GetMapping("/job-day/{jobDayId}")
    public ResponseEntity<List<Booking>> getByJobDay(@PathVariable Long jobDayId) {
        return ResponseEntity.ok(bookingService.findByJobDay(jobDayId));
    }

    // PATCH /api/bookings/{id}/status
    // Update booking status - expert confirms or either party cancels
    @PatchMapping("/{id}/status")
    public ResponseEntity<Booking> updateStatus(
            @PathVariable Long id,
            @RequestBody @Valid UpdateBookingStatusRequest request
    ) {
        return ResponseEntity.ok(bookingService.updateStatus(id, request));
    }

    // GET /api/bookings/{id}/allowed-transitions
    // What status changes are valid right now for this booking
    @GetMapping("/{id}/allowed-transitions")
    public ResponseEntity<Set<BookingStatus>> getAllowedTransitions(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getAllowedTransitions(id));
    }
}