package com.smarttourism.service;

import com.smarttourism.dto.ActivityDtos.BookingRequest;
import com.smarttourism.dto.ActivityDtos.BookingResponse;
import com.smarttourism.dto.ActivityDtos.BookingStatusRequest;
import com.smarttourism.entity.Booking;
import com.smarttourism.entity.Business;
import com.smarttourism.entity.ServiceItem;
import com.smarttourism.entity.User;
import com.smarttourism.enums.ApprovalStatus;
import com.smarttourism.enums.BookingStatus;
import com.smarttourism.enums.NotificationType;
import com.smarttourism.exception.BadRequestException;
import com.smarttourism.exception.ForbiddenException;
import com.smarttourism.exception.ResourceNotFoundException;
import com.smarttourism.repository.BookingRepository;
import com.smarttourism.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final BusinessService businessService;
    private final ServiceItemService serviceItemService;
    private final UserService userService;
    private final NotificationService notificationService;

    public BookingService(
            BookingRepository bookingRepository,
            ReviewRepository reviewRepository,
            BusinessService businessService,
            ServiceItemService serviceItemService,
            UserService userService,
            NotificationService notificationService
    ) {
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.businessService = businessService;
        this.serviceItemService = serviceItemService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @Transactional
    public BookingResponse create(Long touristId, BookingRequest request) {
        User tourist = userService.getEntityById(touristId);
        Business business = businessService.getEntityById(request.businessId());
        if (business.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BadRequestException("Bookings can only be requested for approved businesses.");
        }
        ServiceItem service = serviceItemService.getEntityById(request.serviceId());
        if (!service.getBusiness().getId().equals(business.getId())) {
            throw new BadRequestException("Selected service does not belong to this business.");
        }
        if (!service.isAvailable()) {
            throw new BadRequestException("This service is currently unavailable.");
        }
        if (request.guests() > service.getMaxCapacity()) {
            throw new BadRequestException("Number of guests exceeds service capacity of " + service.getMaxCapacity() + ".");
        }
        if (request.bookingDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Booking date cannot be in the past.");
        }

        BigDecimal totalAmount = service.getPrice().multiply(BigDecimal.valueOf(request.guests()));

        Booking booking = new Booking();
        booking.setBookingReference("KTP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setTourist(tourist);
        booking.setBusiness(business);
        booking.setService(service);
        booking.setBookingDate(request.bookingDate());
        booking.setGuests(request.guests());
        booking.setUnitPrice(service.getPrice());
        booking.setTotalAmount(totalAmount);
        booking.setSpecialRequests(request.specialRequests() == null ? null : request.specialRequests().trim());
        booking.setStatus(BookingStatus.PENDING);

        Booking saved = bookingRepository.save(booking);

        notificationService.notifyUser(
                business.getOwner(),
                "New Booking Request",
                tourist.getFullName() + " requested " + service.getName() + " for " + request.guests() + " guest(s) on " + request.bookingDate() + ".",
                NotificationType.BOOKING,
                "/owner-dashboard.html"
        );
        return toResponse(saved, false);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(Long touristId) {
        Set<Long> reviewedIds = Set.copyOf(reviewRepository.findReviewedBookingIdsByTourist(touristId));
        return bookingRepository.findByTouristIdOrderByCreatedAtDesc(touristId).stream()
                .map(b -> toResponse(b, reviewedIds.contains(b.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getOwnerBookings(Long ownerId) {
        return bookingRepository.findByBusinessOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(b -> toResponse(b, reviewRepository.existsByBookingId(b.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(b -> toResponse(b, reviewRepository.existsByBookingId(b.getId())))
                .toList();
    }

    @Transactional
    public BookingResponse cancelByTourist(Long bookingId, Long touristId) {
        Booking booking = getEntityById(bookingId);
        if (!booking.getTourist().getId().equals(touristId)) {
            throw new ForbiddenException("You can only cancel your own bookings.");
        }
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only pending or confirmed bookings can be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);

        notificationService.notifyUser(
                saved.getBusiness().getOwner(),
                "Booking Cancelled",
                "Booking " + saved.getBookingReference() + " for " + saved.getService().getName() + " was cancelled by the tourist.",
                NotificationType.BOOKING,
                "/owner-dashboard.html"
        );
        return toResponse(saved, false);
    }

    @Transactional
    public BookingResponse updateStatusByOwner(Long bookingId, Long actorId, boolean isAdmin, BookingStatusRequest request) {
        Booking booking = getEntityById(bookingId);
        if (!isAdmin && !booking.getBusiness().getOwner().getId().equals(actorId)) {
            throw new ForbiddenException("You do not have permission to update another owner's booking.");
        }

        BookingStatus current = booking.getStatus();
        BookingStatus next = request.status();

        if (!isValidOwnerTransition(current, next)) {
            throw new BadRequestException("Cannot change booking status from " + current + " to " + next + ".");
        }

        booking.setStatus(next);
        if (request.ownerNote() != null) {
            booking.setOwnerNote(request.ownerNote().trim());
        }
        Booking saved = bookingRepository.save(booking);

        notificationService.notifyUser(
                saved.getTourist(),
                "Booking " + next.name(),
                "Your booking " + saved.getBookingReference() + " at " + saved.getBusiness().getName() + " is now " + next.name() + ".",
                NotificationType.BOOKING,
                "/bookings.html"
        );
        return toResponse(saved, reviewRepository.existsByBookingId(saved.getId()));
    }

    @Transactional(readOnly = true)
    public Booking getEntityById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
    }

    private boolean isValidOwnerTransition(BookingStatus current, BookingStatus next) {
        return switch (current) {
            case PENDING -> next == BookingStatus.CONFIRMED || next == BookingStatus.REJECTED;
            case CONFIRMED -> next == BookingStatus.COMPLETED || next == BookingStatus.CANCELLED;
            default -> false;
        };
    }

    private BookingResponse toResponse(Booking b, boolean reviewed) {
        return new BookingResponse(
                b.getId(), b.getBookingReference(),
                b.getTourist().getId(), b.getTourist().getFullName(), b.getTourist().getEmail(),
                b.getBusiness().getId(), b.getBusiness().getName(),
                b.getBusiness().getDestination().getName(),
                b.getService().getId(), b.getService().getName(), b.getService().getPriceUnit(),
                b.getBookingDate(), b.getGuests(), b.getUnitPrice(), b.getTotalAmount(),
                b.getSpecialRequests(), b.getStatus(), b.getOwnerNote(),
                reviewed, b.getCreatedAt()
        );
    }
}
