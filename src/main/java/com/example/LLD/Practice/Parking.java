package com.example.LLD.Practice;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Parking {
}

enum SpotType {SMALL, MEDIUM , LARGE}

enum VehicleType {BIKE, CAR, TRUCK}

enum SpotStatus {OCCUPIED, AVAILABLE}

enum PaymentMethod {CARD, UPI, CASH}

class Vehicle {
    String vehicleNumber;
    VehicleType vehicleType;
}

class ParkingSpot{
    String id;
    SpotType type;
    SpotStatus status;
    Vehicle vehicle;

    synchronized boolean  park(){
        if(status != SpotStatus.AVAILABLE) return false;

        status = SpotStatus.OCCUPIED;

        return true;
    }

    synchronized void freeSpot(){
        status = SpotStatus.AVAILABLE;
    }
}



class ParkingFloor{
    Map<SpotType, Queue<ParkingSpot>> spotTypeMap = new HashMap<>();

    ParkingFloor(){
        for(SpotType type : SpotType.values()){
            spotTypeMap.put(type, new ConcurrentLinkedQueue<>());
        }
    }

    public ParkingSpot pollSpot(VehicleType type){
        SpotType requiredType = mapVehicleToSpot(type);
        return spotTypeMap.get(requiredType).poll();
    }

    private SpotType mapVehicleToSpot(VehicleType type){
        return switch (type){
            case BIKE -> SpotType.SMALL;
            case CAR -> SpotType.MEDIUM;
            case TRUCK-> SpotType.LARGE;
        };
    }


}

class ParkingSystem{
    List<ParkingFloor> parkingFloorList = new ArrayList<>();
}

class Ticket{
    String ticketId;
    Long entryTime;
    Long exitTime;
    Vehicle vehicle;
    ParkingSpot spot;
    Double amount;
}


interface AssignmentStrategy{
    ParkingSpot assign(List<ParkingFloor> parkingFloors, Vehicle vehicle);
}

class NearestParkingSpot implements AssignmentStrategy{
    @Override
    public ParkingSpot assign(List<ParkingFloor> parkingFloors, Vehicle vehicle){
        ParkingSpot spot;
        for(ParkingFloor floor : parkingFloors){
            if((spot = floor.pollSpot(vehicle.vehicleType)) != null){
                spot.park();
                return spot;
            }
        }

        return null;
    }
}

interface PricingStrategy{
    Double calculatePrice(Ticket ticket);
}

class HourlyPricingStrategy implements PricingStrategy{
    private static final Map<SpotType, Double> RATE =  Map.of(
            SpotType.SMALL, 10.0,
            SpotType.MEDIUM, 20.0,
            SpotType.LARGE, 30.0
    ) ;

    @Override
    public Double calculatePrice(Ticket ticket){
        ticket.exitTime = System.currentTimeMillis();

        long hours = Math.max(1, (ticket.exitTime-ticket.entryTime)/(1000*60*60));

        return RATE.getOrDefault(ticket.spot.type, 20.0)*hours;


    }
}

class ParkingService{
    ParkingSystem parkingSystem;
    AssignmentStrategy assignmentStrategy;
    PricingStrategy pricingStrategy;

    ParkingService(ParkingSystem system, AssignmentStrategy strategy, PricingStrategy pricingStrategy){
        this.parkingSystem = system;
        this.assignmentStrategy = strategy;
        this.pricingStrategy = pricingStrategy;
    }

    Ticket enterParking(Vehicle vehicle){
        ParkingSpot spot = assignmentStrategy.assign(parkingSystem.parkingFloorList, vehicle);
        if(spot == null){
            throw new RuntimeException("Parking full");
        }

        Ticket ticket = new Ticket();
        ticket.entryTime= System.currentTimeMillis();
        ticket.spot= spot;
        ticket.vehicle = vehicle;

        return ticket;
    }

    Ticket exitParking(Vehicle vehicle, Ticket ticket){
        if(vehicle == null){
            throw new RuntimeException("Invalid vehicle");
        }

        if(ticket == null){
            throw new RuntimeException("invalid Ticket");
        }

        if(!ticket.vehicle.equals(vehicle)){
            throw new RuntimeException(("Ticket not for this vehicle"));
        }

        ticket.amount = pricingStrategy.calculatePrice(ticket);

        ticket.spot.freeSpot();
        return ticket;
    }

}
