
package com.smartparking.smartparking;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/parking")
@CrossOrigin
public class ParkingSlotController {

    private final ParkingSlotRepository repository;
    private final BookingRepository bookingRepository;

    public ParkingSlotController(
            ParkingSlotRepository repository,
            BookingRepository bookingRepository) {
        this.repository = repository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping
    public List<ParkingSlot> getAllSlots() {
        return repository.findAll();
    }

    @PostMapping
    public ParkingSlot addSlot(@RequestBody ParkingSlot slot) {
        return repository.save(slot);
    }

    @PutMapping("/{id}/book")
    public ParkingSlot bookSlot(@PathVariable Long id) {

        ParkingSlot slot = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Parking slot not found"));

        if (!slot.isAvailable()) {
            throw new RuntimeException("Slot is already booked");
        }

        slot.setAvailable(false);
        ParkingSlot savedSlot = repository.save(slot);

        Booking booking = new Booking();
        booking.setBookingReference(
                "SP-" + savedSlot.getId() + "-" + System.currentTimeMillis());
        booking.setParkingSlotId(savedSlot.getId());
        booking.setLocation(savedSlot.getLocation());
        booking.setVehicleType(savedSlot.getVehicleType());
        booking.setPricePerHour(savedSlot.getPricePerHour());
        booking.setBookedAt(LocalDateTime.now());

        bookingRepository.save(booking);

        return savedSlot;
    }
}
