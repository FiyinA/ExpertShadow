package com.fiyina.expertshadow.service;


import com.fiyina.expertshadow.DTO.Request.CreateJobDayRequest;
import com.fiyina.expertshadow.exception.BusinessRuleException;
import com.fiyina.expertshadow.exception.ResourceNotFoundException;
import com.fiyina.expertshadow.model.JobDay;
import com.fiyina.expertshadow.model.Listing;
import com.fiyina.expertshadow.repository.JobDayRepository;
import com.fiyina.expertshadow.repository.ListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class JobDayService {
    private final JobDayRepository jobDayRepository;
    private final ListingRepository listingRepository;

    public JobDayService(JobDayRepository jobDayRepository, ListingRepository listingRepository) {
        this.jobDayRepository = jobDayRepository;
        this.listingRepository = listingRepository;
    }

    public JobDay createJobDay(Long listingId, CreateJobDayRequest request) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));

        if (listing.getStatus() != Listing.ListingStatus.ACTIVE) {
            throw new BusinessRuleException("Cannot add job days to a listing that is not active");
        }

        if (request.getDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Job day date must be in the future");
        }

        JobDay jobDay = new JobDay();
        jobDay.setListing(listing);
        jobDay.setDate(request.getDate());
        jobDay.setDescription(request.getDescription());
        jobDay.setAvailableSpots(request.getAvailableSpots());
        jobDay.setPrice(request.getPrice());

        return jobDayRepository.save(jobDay);
    }

    public JobDay cancelJobDay(Long jobDayId) {
        JobDay jobDay = findById(jobDayId);

        if (jobDay.getStatus() == JobDay.JobDayStatus.CANCELLED) {
            throw new BusinessRuleException("Job day is already cancelled");
        }

        jobDay.setStatus(JobDay.JobDayStatus.CANCELLED);
        return jobDayRepository.save(jobDay);
    }

    @Transactional(readOnly = true)
    public JobDay findById(Long jobDayId) {
        return jobDayRepository.findById(jobDayId)
                .orElseThrow(() -> new ResourceNotFoundException("Job day not found with id: " + jobDayId));
    }

    @Transactional(readOnly = true)
    public List<JobDay> findByListing(Long listingId) {
        return jobDayRepository.findByListingId(listingId);
    }

    // Only returns upcoming open job days - what guests should see
    @Transactional(readOnly = true)
    public List<JobDay> findUpcomingByListing(Long listingId) {
        return jobDayRepository.findByListingIdAndStatusAndDateAfter(
                listingId, JobDay.JobDayStatus.OPEN, LocalDate.now()
        );
    }
}
