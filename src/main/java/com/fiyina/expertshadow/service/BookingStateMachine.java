package com.fiyina.expertshadow.service;

import com.fiyina.expertshadow.exception.InvalidStateTransitionException;
import com.fiyina.expertshadow.model.Booking;
import com.fiyina.expertshadow.model.BookingStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class BookingStateMachine {

    private static final Map<BookingStatus, Set<BookingStatus>> ALLOWED_TRANSITIONS = Map.of(
            BookingStatus.REQUESTED, Set.of(BookingStatus.CONFIRMED, BookingStatus.CANCELLED),
            BookingStatus.CONFIRMED, Set.of(BookingStatus.CANCELLED),
            BookingStatus.CANCELLED, Set.of()
    );

    public void transition (Booking booking, BookingStatus newStatus){
        BookingStatus currentStatus = booking.getStatus();

        boolean allowed = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of()).contains(newStatus);

        if (!allowed) {
            throw new InvalidStateTransitionException("Cannot move booking from" + currentStatus + " to " + newStatus);
        }

        booking.setStatus(newStatus);
    }

    public Set<BookingStatus> allowedTransitions(BookingStatus currentStatus) {
        return ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of());
    }
}
