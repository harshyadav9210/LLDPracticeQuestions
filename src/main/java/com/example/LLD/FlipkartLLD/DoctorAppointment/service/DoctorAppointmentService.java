package com.example.LLD.FlipkartLLD.DoctorAppointment.service;

import com.example.LLD.FlipkartLLD.DoctorAppointment.entity.*;
import com.example.LLD.FlipkartLLD.DoctorAppointment.repository.*;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class DoctorAppointmentService {
    private final DoctorRepository doctorRepo;
    private final BookingRepository bookingRepo;
    private final ReentrantLock lock = new ReentrantLock();

    public DoctorAppointmentService(DoctorRepository doctorRepo, BookingRepository bookingRepo) {
        this.doctorRepo = doctorRepo;
        this.bookingRepo = bookingRepo;
    }

    // --------- REGISTER DOCTOR ---------

    public void registerDoctor(String doctorName, String speciality, List<String> slots) {
        lock.lock();
        try {
            if (doctorRepo.exists(doctorName)) {
                doctorRepo.get(doctorName).overwrite(speciality, slots);
            } else {
                doctorRepo.put(doctorName, new Doctor(doctorName, speciality, slots));
            }
        } finally {
            lock.unlock();
        }
    }

    // --------- BOOK APPOINTMENT ---------

    public String bookAppointment(String bookingId, String patientId, String doctorName,
                                  String startTime, boolean addToWaitlistIfBooked) {
        lock.lock();
        try {
            Doctor doctor = doctorRepo.get(doctorName);
            if (doctor == null || !doctor.hasSlot(startTime)) return "Invalid request";

            String slotKey = doctorName + "|" + startTime;

            if (hasConflictingBooking(patientId, startTime, doctorName)) return "Slot already booked";

            // Slot is free — book immediately
            if (!bookingRepo.isSlotBooked(slotKey)) {
                Booking booking = new Booking(bookingId, patientId, doctorName, startTime, BookingStatus.CONFIRMED);
                bookingRepo.addBooking(booking);
                bookingRepo.bookSlot(slotKey, bookingId);
                return "BOOKED";
            }

            // Slot is taken
            if (addToWaitlistIfBooked) {
                Booking booking = new Booking(bookingId, patientId, doctorName, startTime, BookingStatus.WAITLISTED);
                bookingRepo.addBooking(booking);
                bookingRepo.addToWaitlist(slotKey, bookingId);
                return "Added to the waitlist";
            }

            return "Slot already booked";
        } finally {
            lock.unlock();
        }
    }

    // --------- SHOW AVAILABILITY BY SPECIALITY ---------

    public List<String> showAvailabilityBySpeciality(String speciality) {
        lock.lock();
        try {
            List<String[]> available = new ArrayList<>();   // [startTime, doctorName, displaySlot]

            for (Doctor doctor : doctorRepo.getAll()) {
                if (!doctor.getSpeciality().equals(speciality)) continue;

                for (TimeSlot slot : doctor.getAllSlots()) {
                    String slotKey = doctor.getName() + "|" + slot.getStartTime();
                    if (!bookingRepo.isSlotBooked(slotKey)) {
                        available.add(new String[]{slot.getStartTime(), doctor.getName(), slot.toDisplayString()});
                    }
                }
            }

            // Sort: startTime asc, then doctorName asc
            available.sort((a, b) -> {
                int cmp = a[0].compareTo(b[0]);
                if (cmp != 0) return cmp;
                return a[1].compareTo(b[1]);
            });

            List<String> result = new ArrayList<>();
            for (String[] entry : available) {
                result.add("Dr." + entry[1] + ": (" + entry[2] + ")");
            }
            return result;
        } finally {
            lock.unlock();
        }
    }

    // --------- CANCEL BOOKING ---------

    public List<String> cancelBooking(String bookingId) {
        lock.lock();
        try {
            Booking booking = bookingRepo.getBooking(bookingId);
            if (booking == null || booking.getStatus() == BookingStatus.CANCELLED) {
                return List.of("Invalid booking id");
            }

            List<String> result = new ArrayList<>();
            String slotKey = booking.getDoctorName() + "|" + booking.getStartTime();

            // Cancel waitlisted booking — just remove from queue
            if (booking.isWaitlisted()) {
                booking.setStatus(BookingStatus.CANCELLED);
                bookingRepo.removeFromWaitlist(slotKey, bookingId);
                result.add("Booking Cancelled");
                return result;
            }

            // Cancel confirmed booking — free slot and promote from waitlist
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepo.freeSlot(slotKey);
            result.add("Booking Cancelled");

            Queue<String> queue = bookingRepo.getWaitlist(slotKey);
            if (queue != null) {
                while (!queue.isEmpty()) {
                    String nextId = queue.poll();
                    Booking next = bookingRepo.getBooking(nextId);
                    if (next == null || next.getStatus() == BookingStatus.CANCELLED) continue;
                    if (hasConflictingBooking(next.getPatientId(), next.getStartTime(), next.getDoctorName())) continue;

                    next.setStatus(BookingStatus.CONFIRMED);
                    bookingRepo.bookSlot(slotKey, nextId);
                    result.add("Booking confirmed for Booking id: " + nextId);
                    break;
                }
            }

            return result;
        } finally {
            lock.unlock();
        }
    }

    // --------- SHOW APPOINTMENTS BOOKED ---------

    public List<String> showAppointmentsBooked(String userName) {
        lock.lock();
        try {
            List<String> result = new ArrayList<>();
            for (Booking b : bookingRepo.getAllBookings()) {
                if (!b.isConfirmed()) continue;
                if (b.getPatientId().equals(userName)) {
                    result.add("Booking id: " + b.getBookingId() + ", Dr " + b.getDoctorName() + " " + b.getStartTime());
                } else if (b.getDoctorName().equals(userName)) {
                    result.add("Booking id: " + b.getBookingId() + ", " + b.getPatientId() + " " + b.getStartTime());
                }
            }
            return result;
        } finally {
            lock.unlock();
        }
    }

    // --------- HELPER ---------

    private boolean hasConflictingBooking(String patientId, String startTime, String doctorName) {
        for (Booking b : bookingRepo.getAllBookings()) {
            if (b.isConfirmed()
                    && b.getPatientId().equals(patientId)
                    && b.getStartTime().equals(startTime)
                    && !b.getDoctorName().equals(doctorName)) {
                return true;
            }
        }
        return false;
    }
}

