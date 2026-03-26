package com.example.LLD.FlipkartLLD.GymFitness.repository;

import com.example.LLD.FlipkartLLD.GymFitness.entity.Center;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class CenterRepository {
    private final Map<String, Center> centers = new HashMap<>();

    public void put(String name, Center center) { centers.put(name, center); }
    public Center get(String name)              { return centers.get(name); }
    public boolean exists(String name)          { return centers.containsKey(name); }
    public Collection<Center> getAll()          { return centers.values(); }
}

