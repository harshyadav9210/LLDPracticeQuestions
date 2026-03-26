package com.example.LLD.FlipkartLLD.DoctorAppointment.entity;

public class Booking {
    private final String bookingId;
    private final String patientId;
    private final String doctorName;
    private final String startTime;
    private BookingStatus status;

    public Booking(String bookingId, String patientId, String doctorName, String startTime, BookingStatus status) {
        this.bookingId = bookingId;
        this.patientId = patientId;
        this.doctorName = doctorName;
        this.startTime = startTime;
        this.status = status;
    }

    public String getBookingId()      { return bookingId; }
    public String getPatientId()      { return patientId; }
    public String getDoctorName()     { return doctorName; }
    public String getStartTime()      { return startTime; }
    public BookingStatus getStatus()  { return status; }

    public void setStatus(BookingStatus status) { this.status = status; }

    public boolean isConfirmed()  { return status == BookingStatus.CONFIRMED; }
    public boolean isWaitlisted() { return status == BookingStatus.WAITLISTED; }
}

