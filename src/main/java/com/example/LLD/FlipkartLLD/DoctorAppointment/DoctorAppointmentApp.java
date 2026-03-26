package com.example.LLD.FlipkartLLD.DoctorAppointment;

import com.example.LLD.FlipkartLLD.DoctorAppointment.repository.*;
import com.example.LLD.FlipkartLLD.DoctorAppointment.service.*;

import java.util.List;

public class DoctorAppointmentApp {
    public static void main(String[] args) {
        // Wire layers
        DoctorRepository doctorRepo = new DoctorRepository();
        BookingRepository bookingRepo = new BookingRepository();
        DoctorAppointmentService service = new DoctorAppointmentService(doctorRepo, bookingRepo);

        // === Example 1: Register + View Availability ===
        System.out.println("=== Example 1 ===");
        service.registerDoctor("Curious", "Cardiologist", List.of("12:00-13:00", "16:00-17:00"));
        service.registerDoctor("Alpha", "Cardiologist", List.of("09:00-10:00"));

        System.out.println("Availability (Cardiologist):");
        service.showAvailabilityBySpeciality("Cardiologist").forEach(System.out::println);
        // Dr.Alpha: (09:00-10:00)
        // Dr.Curious: (12:00-13:00)
        // Dr.Curious: (16:00-17:00)

        // === Example 2: Book + Verify + Booked List ===
        System.out.println("\n=== Example 2 ===");
        System.out.println(service.bookAppointment("b1", "PatientA", "Alpha", "09:00", false));  // BOOKED

        System.out.println("\nAvailability after b1:");
        service.showAvailabilityBySpeciality("Cardiologist").forEach(System.out::println);

        System.out.println("\nPatientA appointments:");
        service.showAppointmentsBooked("PatientA").forEach(System.out::println);

        System.out.println("\nAlpha appointments:");
        service.showAppointmentsBooked("Alpha").forEach(System.out::println);

        // === Example 3: Waitlist Promotion ===
        System.out.println("\n=== Example 3 ===");
        System.out.println(service.bookAppointment("b2", "PatientB", "Curious", "12:00", false));  // BOOKED
        System.out.println(service.bookAppointment("b3", "PatientC", "Curious", "12:00", true));    // Added to the waitlist

        System.out.println("\nCancel b2:");
        service.cancelBooking("b2").forEach(System.out::println);
        // Booking Cancelled
        // Booking confirmed for Booking id: b3

        System.out.println("\nPatientC appointments:");
        service.showAppointmentsBooked("PatientC").forEach(System.out::println);

        System.out.println("\nCurious appointments:");
        service.showAppointmentsBooked("Curious").forEach(System.out::println);

        // === Edge Cases ===
        System.out.println("\n=== Edge Cases ===");
        System.out.println("Cancel invalid:    " + service.cancelBooking("b999"));
        System.out.println("Already cancelled: " + service.cancelBooking("b2"));

        service.registerDoctor("Beta", "Dermatologist", List.of("09:00-10:00"));
        System.out.println("Conflict:          " + service.bookAppointment("b4", "PatientA", "Beta", "09:00", false));
        // Slot already booked (PatientA has b1 at 09:00 with Alpha)

        System.out.println("\nRe-register Curious:");
        service.registerDoctor("Curious", "Cardiologist", List.of("10:00-11:00", "14:00-15:00"));
        service.showAvailabilityBySpeciality("Cardiologist").forEach(System.out::println);
    }
}
