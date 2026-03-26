package com.example.LLD.FlipkartLLD.DoctorAppointment.repository;

import com.example.LLD.FlipkartLLD.DoctorAppointment.entity.Doctor;

import java.util.HashMap;
import java.util.Map;

public class DoctorRepository {
    private final Map<String, Doctor> doctors = new HashMap<>();

    public void put(String name, Doctor doctor) { doctors.put(name, doctor); }
    public Doctor get(String name)               { return doctors.get(name); }
    public boolean exists(String name)           { return doctors.containsKey(name); }
    public Iterable<Doctor> getAll()             { return doctors.values(); }
}

