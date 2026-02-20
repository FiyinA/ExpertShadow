package com.fiyina.expertshadow.controller;

import com.fiyina.expertshadow.DTO.Request.CreateListingRequest;
import com.fiyina.expertshadow.model.Listing;
import com.fiyina.expertshadow.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    // Create a new listing - user must be a verified expert
    @PostMapping
    public ResponseEntity<Listing> create(
            @RequestParam Long userId,
            @RequestBody @Valid CreateListingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(listingService.createListing(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<Listing>> getAll() {
        return ResponseEntity.ok(listingService.findAll());
    }

    // Get only active listings - what guests browse
    @GetMapping("/active")
    public ResponseEntity<List<Listing>> getActive() {
        return ResponseEntity.ok(listingService.findActive());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Listing> getById(@PathVariable Long id) {
        return ResponseEntity.ok(listingService.findById(id));
    }

    // Get all listings for a specific expert
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Listing>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(listingService.findByUser(userId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Listing> updateStatus(
            @PathVariable Long id,
            @RequestParam Listing.ListingStatus status
    ) {
        return ResponseEntity.ok(listingService.updateStatus(id, status));
    }
}
