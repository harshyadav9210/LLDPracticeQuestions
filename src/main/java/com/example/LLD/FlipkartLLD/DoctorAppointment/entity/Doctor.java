package com.example.LLD.FlipkartLLD.DoctorAppointment.entity;

import java.util.*;

public class Doctor {
    private final String name;
    private String speciality;
    private final Map<String, TimeSlot> slots;  // startTime → TimeSlot

    public Doctor(String name, String speciality, List<String> slotStrings) {
        this.name = name;
        this.speciality = speciality;
        this.slots = new LinkedHashMap<>();
        for (String s : slotStrings) {
            TimeSlot slot = new TimeSlot(s);
            slots.put(slot.getStartTime(), slot);
        }
    }

    public String getName()       { return name; }
    public String getSpeciality() { return speciality; }

    public boolean hasSlot(String startTime)       { return slots.containsKey(startTime); }
    public List<TimeSlot> getAllSlots()             { return new ArrayList<>(slots.values()); }

    public void overwrite(String speciality, List<String> slotStrings) {
        this.speciality = speciality;
        this.slots.clear();
        for (String s : slotStrings) {
            TimeSlot slot = new TimeSlot(s);
            slots.put(slot.getStartTime(), slot);
        }
    }
}

