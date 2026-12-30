package com.hotel.managementsystem.service;

import com.hotel.managementsystem.dto.BookingResponse;
import com.hotel.managementsystem.dto.CancelBookingRequest;
import com.hotel.managementsystem.dto.CreateBookingRequest;
import com.hotel.managementsystem.entity.*;
import com.hotel.managementsystem.repository.BookingRepository;
import com.hotel.managementsystem.repository.CustomerRepository;
import com.hotel.managementsystem.repository.RateRepository;
import com.hotel.managementsystem.repository.RoomRepository;
import com.hotel.managementsystem.repository.ShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/** Shows how the repositories are used together to stop double booking. */
@Service
public class BookingService {

    /** Decides which calendar day a check-in falls on, and so how many nights a stay is. */
    static final ZoneId HOTEL_ZONE = ZoneId.of("Africa/Lagos");

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final ShiftRepository shiftRepository;
    private final RateRepository rateRepository;

    public BookingService(RoomRepository roomRepository, BookingRepository bookingRepository,
                          CustomerRepository customerRepository, ShiftRepository shiftRepository,
                          RateRepository rateRepository) {
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.shiftRepository = shiftRepository;
        this.rateRepository = rateRepository;
    }

    /**
     * 1. Lock the room row (SELECT ... FOR UPDATE). A second booking for the same room waits here.
     * 2. Check for an overlapping booking (fast, thanks to idx_Booking_room_dates).
     * 3. Price the stay and save. The lock is released on commit, and the waiting request then sees this booking.
     *
     * companyId comes from the logged-in receptionist, never from the request. Another hotel's room
     * or shift gets the same 404 as one that doesn't exist.
     */
    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request, UUID companyId) {
        if (!request.checkOut().isAfter(request.checkIn())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-out must be after check-in");
        }
        Room room = roomRepository.findByIdForUpdate(request.roomId())
                .filter(r -> r.getHotelCompanyId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
        String maxGuests = room.getRoomTypeId().getMaxguests();   // text column, null means no limit was set
        if (maxGuests != null && request.guestCount() > Integer.parseInt(maxGuests)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Room " + room.getRoomNo() + " takes at most " + maxGuests + " guests");
        }
        if (bookingRepository.existsOverlap(room.getId(), request.checkIn(), request.checkOut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Room " + room.getRoomNo() + " is already booked for that time");
        }

        Booking booking = new Booking();
        booking.setHotelId(room.getHotelCompanyId());
        booking.setRoom(room);
        booking.setRoomTypeId(room.getRoomTypeId());
        if (request.customerId() != null) {
            booking.setCustomerId(customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found")));
        }
        if (request.shiftId() != null) {
            if (!shiftRepository.existsByIdAndCompanyId_Id(request.shiftId(), companyId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found");
            }
            booking.setShift(shiftRepository.getReferenceById(request.shiftId()));
        }
        booking.setCheckIn(request.checkIn());
        booking.setCheckOut(request.checkOut());
        booking.setRateType(request.rateType());
        booking.setBookingSource(request.source());
        booking.setGuestCount(request.guestCount());
        booking.setPhone(request.phone());
        booking.setBookingStatus(bookingStatus.reserved);
        setPrice(booking);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    /** The guest has arrived. Locks the booking, then the room, so only one request can fill it. */
    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public BookingResponse checkIn(UUID bookingId, UUID companyId) {
        Booking booking = lockWithStatus(bookingId, companyId, bookingStatus.reserved);
        Instant now = Instant.now();
        LocalDate arrivalDay = LocalDate.ofInstant(booking.getCheckIn(), HOTEL_ZONE);
        if (LocalDate.ofInstant(now, HOTEL_ZONE).isBefore(arrivalDay)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Check-in is on " + arrivalDay);
        }
        if (!now.isBefore(booking.getCheckOut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This booking's dates have passed");
        }
        Room room = lockRoom(booking);
        if (room.getRoomStatus() != roomStatus.Available) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Room " + room.getRoomNo() + " is not ready: " + room.getRoomStatus());
        }
        room.setRoomStatus(roomStatus.Occupied);
        booking.setBookingStatus(bookingStatus.checked_in);
        return BookingResponse.from(booking);
    }

    /** The guest has left, on time or early. The dates become bookable again and the room needs cleaning. */
    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public BookingResponse checkOut(UUID bookingId, UUID companyId) {
        Booking booking = lockWithStatus(bookingId, companyId, bookingStatus.checked_in);
        lockRoom(booking).setRoomStatus(roomStatus.Dirty);
        booking.setBookingStatus(bookingStatus.checked_out);
        return BookingResponse.from(booking);
    }

    /** Only before check-in. Money already paid is not refunded here: record a Refund payment. */
    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public BookingResponse cancel(UUID bookingId, CancelBookingRequest request, UUID companyId) {
        Booking booking = lockWithStatus(bookingId, companyId, bookingStatus.reserved);
        booking.setCancel_reason(request.reason());
        booking.setBookingStatus(bookingStatus.cancelled);
        return BookingResponse.from(booking);
    }

    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public BookingResponse get(UUID bookingId, UUID companyId) {
        return bookingRepository.findById(bookingId)
                .filter(b -> b.getHotelId().getId().equals(companyId))
                .map(BookingResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    /** Bookings with this status whose check-in falls on these days, both included. */
    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public List<BookingResponse> list(bookingStatus status, LocalDate from, LocalDate to, UUID companyId) {
        LocalDate first = from != null ? from : LocalDate.now(HOTEL_ZONE);
        LocalDate last = to != null ? to : first;
        return bookingRepository.findByHotelId_IdAndBookingStatusAndCheckInBetweenOrderByCheckIn(companyId, status,
                        first.atStartOfDay(HOTEL_ZONE).toInstant(), endOf(last)).stream()
                .map(BookingResponse::from).toList();
    }

    /** Guests still in the hotel who are due out by the end of this day, including overdue ones. */
    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public List<BookingResponse> departures(LocalDate day, UUID companyId) {
        return bookingRepository.findByHotelId_IdAndBookingStatusAndCheckOutBeforeOrderByCheckOut(companyId,
                        bookingStatus.checked_in, endOf(day != null ? day : LocalDate.now(HOTEL_ZONE))).stream()
                .map(BookingResponse::from).toList();
    }

    private static Instant endOf(LocalDate day) {
        return day.plusDays(1).atStartOfDay(HOTEL_ZONE).toInstant().minusMillis(1);
    }

    private Booking lockWithStatus(UUID bookingId, UUID companyId, bookingStatus expected) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .filter(b -> b.getHotelId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (booking.getBookingStatus() != expected) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking is " + booking.getBookingStatus());
        }
        return booking;
    }

    private Room lockRoom(Booking booking) {
        if (booking.getRoom() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking has no room");
        }
        return roomRepository.findByIdForUpdate(booking.getRoom().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
    }

    /**
     * Nightly: the rate valid on the check-in day, times the number of nights.
     * Hourly: the price of the shortest block that covers the whole stay.
     * If several rates fit, the one that started most recently wins, so a seasonal rate beats an open-ended one.
     */
    private void setPrice(Booking booking) {
        LocalDate firstDay = LocalDate.ofInstant(booking.getCheckIn(), HOTEL_ZONE);
        LocalDate lastDay = LocalDate.ofInstant(booking.getCheckOut(), HOTEL_ZONE);
        Duration stay = Duration.between(booking.getCheckIn(), booking.getCheckOut());
        boolean hourly = booking.getRateType() == rateType.hourly;

        Comparator<Rate> newestFirst = Comparator.comparing(Rate::getValidFrom,
                Comparator.nullsFirst(Comparator.<Date>naturalOrder())).reversed();
        Comparator<Rate> best = hourly
                ? Comparator.comparing(Rate::getBlockHours).thenComparing(newestFirst)
                : newestFirst;

        Rate rate = rateRepository.findActiveForPricing(booking.getRoomTypeId().getId(), booking.getRateType(),
                        Date.from(firstDay.atStartOfDay(HOTEL_ZONE).toInstant())).stream()
                .filter(r -> !hourly || (r.getBlockHours() != null
                        && stay.compareTo(Duration.ofHours(r.getBlockHours())) <= 0))
                .min(best)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "No active " + booking.getRateType() + " rate covers this stay"));

        // Arriving and leaving on the same day still costs one night.
        long units = hourly ? 1 : Math.max(1, ChronoUnit.DAYS.between(firstDay, lastDay));
        booking.setUnitPrice(rate.getPrice());
        booking.setUnitTotal(Math.multiplyExact(rate.getPrice(), units));
    }
}
