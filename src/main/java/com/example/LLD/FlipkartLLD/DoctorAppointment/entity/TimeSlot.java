package com.example.LLD.FlipkartLLD.DoctorAppointment.entity;

public class TimeSlot {
    private final String startTime;
    private final String endTime;

    public TimeSlot(String slot) {
        String[] parts = slot.split("-");
        this.startTime = parts[0];
        this.endTime = parts[1];
    }

    public String getStartTime() { return startTime; }
    public String getEndTime()   { return endTime; }

    public String toDisplayString() { return startTime + "-" + endTime; }
}

