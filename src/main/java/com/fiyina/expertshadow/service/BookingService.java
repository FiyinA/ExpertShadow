package com.fiyina.expertshadow.service;


import com.fiyina.expertshadow.DTO.Request.CreateBookingRequest;
import com.fiyina.expertshadow.DTO.Request.UpdateBookingStatusRequest;
import com.fiyina.expertshadow.exception.BusinessRuleException;
import com.fiyina.expertshadow.exception.ResourceNotFoundException;
import com.fiyina.expertshadow.model.*;
import com.fiyina.expertshadow.repository.BookingRepository;
import com.fiyina.expertshadow.repository.JobDayRepository;
import com.fiyina.expertshadow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class BookingService {
    private final BookingRepository bookingRepository;
    private final JobDayRepository jobDayRepository;
    private final UserRepository userRepository;
    private final BookingStateMachine stateMachine;
    private final NotificationService notificationService;

    public BookingService(
            BookingRepository bookingRepository,
            JobDayRepository jobDayRepository,
            UserRepository userRepository,
            BookingStateMachine stateMachine,
            NotificationService notificationService
    ) {
        this.bookingRepository = bookingRepository;
        this.jobDayRepository = jobDayRepository;
        this.userRepository = userRepository;
        this.stateMachine = stateMachine;
        this.notificationService = notificationService;
    }

    public Booking createBooking(CreateBookingRequest request) {
        JobDay jobDay = jobDayRepository.findById(request.getJobDayId())
                .orElseThrow(() -> new ResourceNotFoundException("Job day not found with id: " + request.getJobDayId()));

        User guest = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

        // Rule 1: Job day must be open
        if (jobDay.getStatus() != JobDay.JobDayStatus.OPEN) {
            throw new BusinessRuleException("This job day is not open for bookings");
        }

        // Rule 2: Self booking prevention
        // Check if the guest is the same person as the expert who owns this listing
        Long expertId = jobDay.getListing().getUser().getId();
        if (expertId.equals(guest.getId())) {
            throw new BusinessRuleException("You cannot book your own job day");
        }

        // Rule 3: No spots remaining
        if (jobDay.isFull()) {
            throw new BusinessRuleException("This job day is fully booked");
        }

        // Rule 4: Guest cannot book the same job day twice
        boolean alreadyBooked = bookingRepository.existsByJobDayIdAndUserIdAndStatusNot(
                jobDay.getId(), guest.getId(), BookingStatus.CANCELLED
        );
        if (alreadyBooked) {
            throw new BusinessRuleException("You already have an active booking for this job day");
        }

        Booking booking = new Booking();
        booking.setJobDay(jobDay);
        booking.setUser(guest);
        booking.setAgreedPrice(jobDay.getPrice()); // price locked at booking time
        booking.setGuestNote(request.getGuestNote());
        booking.setStatus(BookingStatus.REQUESTED);

        Booking saved = bookingRepository.save(booking);

        // Notify expert of new request
        notificationService.notify(saved, BookingStatus.REQUESTED);

        return saved;
    }

    public Booking updateStatus(Long bookingId, UpdateBookingStatusRequest request) {
        Booking booking = findById(bookingId);

        // Let the state machine decide if this transition is allowed
        stateMachine.transition(booking, request.getStatus());

        if (request.getStatus() == BookingStatus.CANCELLED) {
            booking.setCancellationReason(request.getCancellationReason());
        }

        Booking saved = bookingRepository.save(booking);

        // Notify relevant parties of status change
        notificationService.notify(saved, request.getStatus());

        return saved;
    }

    // Returns what status transitions are valid right now for this booking
    public Set<BookingStatus> getAllowedTransitions(Long bookingId) {
        Booking booking = findById(bookingId);
        return stateMachine.allowedTransitions(booking.getStatus());
    }

    @Transactional(readOnly = true)
    public Booking findById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
    }

    @Transactional(readOnly = true)
    public List<Booking> findByUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Booking> findByJobDay(Long jobDayId) {
        return bookingRepository.findByJobDayId(jobDayId);
    }
}
