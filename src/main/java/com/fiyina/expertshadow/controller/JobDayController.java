package com.fiyina.expertshadow.controller;

import com.fiyina.expertshadow.DTO.Request.CreateJobDayRequest;
import com.fiyina.expertshadow.model.JobDay;
import com.fiyina.expertshadow.service.JobDayService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-days")
public class JobDayController {

    private final JobDayService jobDayService;

    public JobDayController(JobDayService jobDayService) {
        this.jobDayService = jobDayService;
    }

    // POST /api/job-days?listingId=1
    // Expert posts a specific day they are available
    @PostMapping
    public ResponseEntity<JobDay> create(
            @RequestParam Long listingId,
            @RequestBody @Valid CreateJobDayRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobDayService.createJobDay(listingId, request));
    }

    // GET /api/job-days/{id}
    // Get a single job day
    @GetMapping("/{id}")
    public ResponseEntity<JobDay> getById(@PathVariable Long id) {
        return ResponseEntity.ok(jobDayService.findById(id));
    }

    // GET /api/job-days/listing/{listingId}
    // Get all job days for a listing
    @GetMapping("/listing/{listingId}")
    public ResponseEntity<List<JobDay>> getByListing(@PathVariable Long listingId) {
        return ResponseEntity.ok(jobDayService.findByListing(listingId));
    }

    // GET /api/job-days/listing/{listingId}/upcoming
    // Get only upcoming open job days - what guests see when browsing
    @GetMapping("/listing/{listingId}/upcoming")
    public ResponseEntity<List<JobDay>> getUpcoming(@PathVariable Long listingId) {
        return ResponseEntity.ok(jobDayService.findUpcomingByListing(listingId));
    }

    // PATCH /api/job-days/{id}/cancel
    // Expert cancels a job day
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<JobDay> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(jobDayService.cancelJobDay(id));
    }
}