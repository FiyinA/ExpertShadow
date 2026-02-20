package com.fiyina.expertshadow.service;

import com.fiyina.expertshadow.model.Booking;
import com.fiyina.expertshadow.model.BookingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    //Called every time a booking status changes
    public void notify(Booking booking, BookingStatus status) {
        switch(status){
            case REQUESTED -> onBookingRequest(booking);
            case CONFIRMED -> onBookingConfirmed(booking);
            case CANCELLED -> onBookingCancelled(booking);
        }
    }

    private void onBookingRequest(Booking booking){
        log.info("[NOTIFICATION] New booking request #{} from guest '{}' for Job Day on {} (Listing:'{}')",
                booking.getId(),
                booking.getUser().getName(),
                booking.getJobDay().getListing().getUser().getName(),
                booking.getJobDay().getDate()
        );
    }

    private void onBookingConfirmed(Booking booking){
        log.info("[NOTIFICATION] Booking #{} confirmed for guest '{}' for Job Day on {} (Listing:'{}')",
                booking.getId(),
                booking.getUser().getName(),
                booking.getJobDay().getListing().getUser().getName(),
                booking.getJobDay().getDate()
        );
    }

    private void onBookingCancelled(Booking booking){
        log.info("[NOTIFICATION] Booking #{} cancelled Reason: {}",
                booking.getId(),
                booking.getCancellationReason() != null ? booking.getCancellationReason() : "No Reason provided"
        );
    }

}
