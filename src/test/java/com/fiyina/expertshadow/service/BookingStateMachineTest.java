package com.fiyina.expertshadow.service;

import com.fiyina.expertshadow.exception.InvalidStateTransitionException;
import com.fiyina.expertshadow.model.Booking;
import com.fiyina.expertshadow.model.BookingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingStateMachineTest {

    private BookingStateMachine stateMachine;

    @BeforeEach
    void setUp() {
        stateMachine = new BookingStateMachine();
    }

    // ---- Valid transitions ----

    @Test
    void requestedCanBecomeConfirmed() {
        Booking booking = bookingWithStatus(BookingStatus.REQUESTED);
        stateMachine.transition(booking, BookingStatus.CONFIRMED);
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    void requestedCanBecomeCancelled() {
        Booking booking = bookingWithStatus(BookingStatus.REQUESTED);
        stateMachine.transition(booking, BookingStatus.CANCELLED);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    @Test
    void confirmedCanBecomeCancelled() {
        Booking booking = bookingWithStatus(BookingStatus.CONFIRMED);
        stateMachine.transition(booking, BookingStatus.CANCELLED);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    // ---- Invalid transitions ----

    @Test
    void confirmedCannotBecomeRequested() {
        Booking booking = bookingWithStatus(BookingStatus.CONFIRMED);
        assertThrows(InvalidStateTransitionException.class,
                () -> stateMachine.transition(booking, BookingStatus.REQUESTED));
    }

    @Test
    void cancelledCannotBecomeAnything() {
        Booking booking = bookingWithStatus(BookingStatus.CANCELLED);
        assertThrows(InvalidStateTransitionException.class,
                () -> stateMachine.transition(booking, BookingStatus.CONFIRMED));
        assertThrows(InvalidStateTransitionException.class,
                () -> stateMachine.transition(booking, BookingStatus.REQUESTED));
    }

    @Test
    void cancelledCannotBecomeCancelledAgain() {
        Booking booking = bookingWithStatus(BookingStatus.CANCELLED);
        assertThrows(InvalidStateTransitionException.class,
                () -> stateMachine.transition(booking, BookingStatus.CANCELLED));
    }

    // ---- Allowed transitions helper ----

    @Test
    void allowedTransitionsForRequestedAreCorrect() {
        var allowed = stateMachine.allowedTransitions(BookingStatus.REQUESTED);
        assertTrue(allowed.contains(BookingStatus.CONFIRMED));
        assertTrue(allowed.contains(BookingStatus.CANCELLED));
        assertEquals(2, allowed.size());
    }

    @Test
    void allowedTransitionsForConfirmedAreCorrect() {
        var allowed = stateMachine.allowedTransitions(BookingStatus.CONFIRMED);
        assertTrue(allowed.contains(BookingStatus.CANCELLED));
        assertEquals(1, allowed.size());
    }

    @Test
    void allowedTransitionsForCancelledAreEmpty() {
        var allowed = stateMachine.allowedTransitions(BookingStatus.CANCELLED);
        assertTrue(allowed.isEmpty());
    }

    private Booking bookingWithStatus(BookingStatus status) {
        Booking booking = new Booking();
        booking.setStatus(status);
        return booking;
    }
}
