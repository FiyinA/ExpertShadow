package com.fiyina.expertshadow.service;

import com.fiyina.expertshadow.DTO.Request.CreateListingRequest;
import com.fiyina.expertshadow.exception.BusinessRuleException;
import com.fiyina.expertshadow.exception.ResourceNotFoundException;
import com.fiyina.expertshadow.model.Listing;
import com.fiyina.expertshadow.model.User;
import com.fiyina.expertshadow.repository.ListingRepository;
import com.fiyina.expertshadow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



import java.util.List;

@Service
public class ListingService {
    private ListingRepository listingRepository;

    private final UserRepository userRepository;

    public ListingService(ListingRepository listingRepository, UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    public Listing createListing(Long userId, CreateListingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Only verified experts can post listings
        if (!user.isExpert()) {
            throw new BusinessRuleException("Only verified experts can create listings");
        }

        Listing listing = new Listing();
        listing.setUser(user);
        listing.setTitle(request.getTitle());
        listing.setDescription(request.getDescription());
        listing.setCategory(request.getCategory());
        listing.setDurationHours(request.getDurationHours());
        listing.setLocation(request.getLocation());

        return listingRepository.save(listing);
    }

    public Listing updateStatus(Long listingId, Listing.ListingStatus newStatus) {
        Listing listing = findById(listingId);
        listing.setStatus(newStatus);
        return listingRepository.save(listing);
    }

    @Transactional(readOnly = true)
    public Listing findById(Long listingId) {
        return listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));
    }

    @Transactional(readOnly = true)
    public List<Listing> findAll() {
        return listingRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Listing> findByUser(Long userId) {
        return listingRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Listing> findActive() {
        return listingRepository.findByStatus(Listing.ListingStatus.ACTIVE);
    }
}
