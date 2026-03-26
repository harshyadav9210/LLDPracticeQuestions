package com.example.LLD.ParkingSystem;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingSystem {
    public static void main(String[] args){

    }
}

enum SpotType {
    SMALL, MEDIUM, LARGE
}

enum VehicleType {
    BIKE, CAR, TRUCK
}

enum PaymentMethod{
    CARD, UPI, CASH
}

enum SpotStatus {
    AVAILABLE, OCCUPIED
}

enum PaymentStatus{
    SUCCESS, FAILED
}

class ParkingSpot{
    String spotId;
    SpotType spotType;
    SpotStatus status;
    Vehicle vehicle;
    private final ReentrantLock lock = new ReentrantLock();


     boolean park(Vehicle vehicle){
        lock.lock();
        try{
            if(status == SpotStatus.OCCUPIED) return false;
            status = SpotStatus.OCCUPIED;
            this.vehicle = vehicle;
            return true;
        }finally {
            lock.unlock();
        }

    }

    void free(){
        lock.lock();
        try{
            this.vehicle = null;
            status = SpotStatus.AVAILABLE;
        }finally {
            lock.unlock();
        }

    }
}

class ParkingFloor{
    Map<SpotType, Queue<ParkingSpot>> spotMap = new EnumMap<>(SpotType.class);

    ParkingFloor(){
        for(SpotType type : SpotType.values()){
            spotMap.put(type, new ConcurrentLinkedQueue<>());
        }
    }

    ParkingSpot pollSpot(SpotType type){
        return spotMap.get(type).poll();
    }

    void freeSpot(ParkingSpot spot, VehicleType vehicleType){
        SpotType required = mapVehicleToSpot(vehicleType);
        spotMap.get(required).offer(spot);
    }

    SpotType mapVehicleToSpot(VehicleType vehicleType){
        return switch(vehicleType){
            case BIKE -> SpotType.SMALL;
            case CAR ->  SpotType.MEDIUM;
            case TRUCK -> SpotType.LARGE;
        };
    }
}

class ParkingLot {
    List<ParkingFloor> parkingFloors = new ArrayList<>();

    void addParkingFloor(ParkingFloor parkingFloor) {
        parkingFloors.add(parkingFloor);
    }

}

class Payment{
    String paymentId;
    PaymentMethod method;
    PaymentStatus status;
    double amount;
}

class Vehicle{
    String vehicleNumber;
    VehicleType type;

    public VehicleType getType(){
        return type;
    }
}

class Ticket{
    String ticketId;
    ParkingSpot spot;
    ParkingFloor floor;
    Vehicle vehicle;
    Payment payment;
    long entryTime;
    long exitTime;
    double amount;

}

interface PaymentStrategy{
    Payment pay(double amount);
}

class CardPayment implements PaymentStrategy{
    @Override
    public Payment pay(double amount){
        Payment p = new Payment();
        p.amount = amount;
        p.method = PaymentMethod.CARD;
        p.status = PaymentStatus.SUCCESS;

        return p;
    }
}

interface ParkingAssignmentStrategy{
    ParkingSpot assignSpot(List<ParkingFloor> parkingFloors, Vehicle vehicle);
}

class FirstAvailableSpotStrategy implements ParkingAssignmentStrategy{

    @Override
    public ParkingSpot assignSpot(List<ParkingFloor> parkingFloors, Vehicle vehicle){
        for (ParkingFloor floor : parkingFloors) {
            SpotType required = floor.mapVehicleToSpot(vehicle.getType());
            ParkingSpot spot;
            while ((spot = floor.pollSpot(required)) != null) {
                if (spot.park(vehicle)) {
                    return spot; // atomically reserved
                }
            }
        }

        return null;
    }
}

interface PricingStrategy{
    double calculate(Ticket ticket);
}

class HourlyPricingStrategy implements PricingStrategy{
    private static final Map<SpotType, Double> RATE = Map.of(
            SpotType.SMALL, 10.0,
            SpotType.MEDIUM, 20.0,
            SpotType.LARGE, 30.0
    );
    @Override
    public double calculate(Ticket ticket){
        SpotType spotType = ticket.spot.spotType;
        long hours = Math.max(1, (ticket.exitTime- ticket.entryTime)/3600000);
        return RATE.getOrDefault(spotType, 20.0)*hours;
    }
}

class ParkingService{
    ParkingLot parkingLot;
    ParkingAssignmentStrategy assignmentStrategy;
    PricingStrategy pricingStrategy;

    ParkingService(ParkingLot lot, ParkingAssignmentStrategy assignmentStrategy, PricingStrategy pricingStrategy ){
        this.parkingLot = lot;
        this.assignmentStrategy = assignmentStrategy;
        this.pricingStrategy = pricingStrategy;
    }

    Ticket entry(Vehicle vehicle){
        ParkingSpot spot = assignmentStrategy.assignSpot(parkingLot.parkingFloors, vehicle);
        if(spot == null){
            throw new RuntimeException("Parking Full");
        }

        Ticket ticket = new Ticket();
        ticket.vehicle = vehicle;
        ticket.entryTime = System.currentTimeMillis();
        ticket.spot = spot;

        return ticket;
    }

    Ticket exit(Ticket ticket, PaymentStrategy paymentStrategy){
        ticket.exitTime = System.currentTimeMillis();
        ticket.amount = pricingStrategy.calculate(ticket);

        ticket.spot.free();

        ticket.floor.freeSpot(ticket.spot, ticket.vehicle.getType());

        Payment payment =paymentStrategy.pay(ticket.amount);

        if(payment == null || payment.status == PaymentStatus.FAILED){
            throw new RuntimeException("Payment Failed");
        }

        ticket.payment = payment;

        return ticket;

    }
}



