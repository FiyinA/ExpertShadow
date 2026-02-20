package com.fiyina.expertshadow.repository;

import com.fiyina.expertshadow.model.JobDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface JobDayRepository extends JpaRepository<JobDay, Long> {
    List<JobDay> findByListingId(Long listingId);
    List<JobDay> findByListingIdAndStatusAndDateAfter(Long listingId, JobDay.JobDayStatus status, LocalDate date);
}
