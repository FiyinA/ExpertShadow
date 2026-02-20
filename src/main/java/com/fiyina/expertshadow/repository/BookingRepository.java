package com.fiyina.expertshadow.repository;

import com.fiyina.expertshadow.model.Booking;
import com.fiyina.expertshadow.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByJobDayId(Long expertId);
    //Used to prevent a guest booking the same job day twice
    boolean existsByJobDayIdAndUserIdAndStatusNot(Long userId, Long jobDayId, BookingStatus status);
}
