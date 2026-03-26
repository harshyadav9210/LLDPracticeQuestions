package com.example.LLD.AmazonLocker;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantLock;

/*
 * ============================================================
 *              AMAZON LOCKER SYSTEM — LLD
 * ============================================================
 *
 * Requirements:
 * 1. Multiple LockerLocations, each with compartments of varying sizes (S/M/L/XL)
 * 2. Delivery agent delivers a Package → system assigns a suitable compartment
 * 3. Customer receives an OTP to pick up the package
 * 4. OTP verification on pickup
 * 5. Auto-expiry if not picked up within a time window
 * 6. Notification on delivery & pickup
 * 7. Thread-safe compartment locking (like ParkingSpot)
 *
 * Entities:
 *  1. LockerCompartment  (≈ ParkingSpot)
 *  2. LockerLocation     (≈ ParkingFloor)
 *  3. LockerSystem        (≈ ParkingLot)
 *  4. Package
 *  5. Order (ties Package → Compartment + OTP + timestamps)
 *
 * Strategies:
 *  - LockerAssignmentStrategy  (≈ ParkingAssignmentStrategy)
 *  - NotificationService
 *
 * Orchestrator:
 *  - LockerService             (≈ ParkingService)
 */

public class AmazonLockerSystem {
    public static void main(String[] args) {

    }
}

// ======================== ENUMS ========================

enum LockerSize {
    SMALL, MEDIUM, LARGE, XL
}

enum PackageSize {
    SMALL, MEDIUM, LARGE, XL
}

enum LockerStatus {
    AVAILABLE, OCCUPIED, OUT_OF_SERVICE
}

enum OrderStatus {
    CREATED, DELIVERED, PICKED_UP, EXPIRED
}

// ======================== CORE ENTITIES ========================

// Analogous to ParkingSpot
class LockerCompartment {
    String compartmentId;
    LockerSize size;
    LockerStatus status;
    Package pkg;
    private final ReentrantLock lock = new ReentrantLock();

    LockerCompartment(String compartmentId, LockerSize size) {
        this.compartmentId = compartmentId;
        this.size = size;
        this.status = LockerStatus.AVAILABLE;
    }

    boolean occupy() {
        lock.lock();
        try {
            if (status != LockerStatus.AVAILABLE) return false;
            this.status = LockerStatus.OCCUPIED;
            return true;
        } finally {
            lock.unlock();
        }
    }

    void assignPackage(Package pkg){
        this.pkg = pkg;
    }

    void release() {
        lock.lock();
        try {
            this.pkg = null;
            this.status = LockerStatus.AVAILABLE;
        } finally {
            lock.unlock();
        }
    }
}

// Analogous to ParkingFloor
class LockerLocation {
    String locationId;
    String address;
    Map<LockerSize, Queue<LockerCompartment>> compartmentMap = new EnumMap<>(LockerSize.class);

    LockerLocation(String locationId, String address) {
        this.locationId = locationId;
        this.address = address;
        for (LockerSize size : LockerSize.values()) {
            compartmentMap.put(size, new ConcurrentLinkedQueue<>());
        }
    }

    void addCompartment(LockerCompartment compartment) {
        compartmentMap.get(compartment.size).offer(compartment);
    }

    LockerCompartment getAvailableCompartment(PackageSize packageSize) {
        LockerSize required = mapPackageToLocker(packageSize);
        LockerCompartment compartment;
        while((compartment = compartmentMap.get(required).poll()) != null){
            if(compartment.occupy()){
                return compartment;
            }
        }
        return null;
    }

    void returnCompartment(LockerCompartment compartment) {
        compartmentMap.get(compartment.size).offer(compartment);
    }

    LockerSize mapPackageToLocker(PackageSize packageSize) {
        return switch (packageSize) {
            case SMALL  -> LockerSize.SMALL;
            case MEDIUM -> LockerSize.MEDIUM;
            case LARGE  -> LockerSize.LARGE;
            case XL     -> LockerSize.XL;
        };
    }
}

// Analogous to ParkingLot
class LockerSystem {
    List<LockerLocation> locations = new ArrayList<>();

    void addLocation(LockerLocation location) {
        locations.add(location);
    }
}

// ======================== DOMAIN OBJECTS ========================

class Package {
    String packageId;
    PackageSize size;
    String recipientContact; // email or phone

    Package(String packageId, PackageSize size, String recipientContact) {
        this.packageId = packageId;
        this.size = size;
        this.recipientContact = recipientContact;
    }
}

class Order {
    String orderId;
    Package pkg;
    LockerCompartment compartment;
    LockerLocation location;
    String otp;
    OrderStatus status;
    long deliveryTime;
    long expiryTime;

    Order(String orderId, Package pkg, LockerCompartment compartment,
          LockerLocation location, String otp) {
        this.orderId = orderId;
        this.pkg = pkg;
        this.compartment = compartment;
        this.location = location;
        this.otp = otp;
        this.status = OrderStatus.DELIVERED;
        this.deliveryTime = System.currentTimeMillis();
        this.expiryTime = deliveryTime + (3 * 24 * 60 * 60 * 1000L); // 3 days
    }
}

// ======================== STRATEGIES ========================

// Result object to pair compartment with its location
class LockerAssignmentResult {
    LockerCompartment compartment;
    LockerLocation location;

    LockerAssignmentResult(LockerCompartment compartment, LockerLocation location) {
        this.compartment = compartment;
        this.location = location;
    }
}

// Analogous to ParkingAssignmentStrategy
interface LockerAssignmentStrategy {
    LockerAssignmentResult assignCompartment(List<LockerLocation> locations, PackageSize packageSize);
}

// Analogous to FirstAvailableSpotStrategy
class NearestAvailableStrategy implements LockerAssignmentStrategy {
    @Override
    public LockerAssignmentResult assignCompartment(List<LockerLocation> locations, PackageSize packageSize) {
        for (LockerLocation location : locations) {
            LockerCompartment compartment = location.getAvailableCompartment(packageSize);
            if (compartment != null) {
                return new LockerAssignmentResult(compartment, location);
            }

        }
        return null;
    }
}

// Notification strategy
interface NotificationService {
    void notify(String contact, String message);
}

class EmailNotificationService implements NotificationService {
    @Override
    public void notify(String contact, String message) {
        System.out.println("Email to [" + contact + "]: " + message);
    }
}

class SmsNotificationService implements NotificationService {
    @Override
    public void notify(String contact, String message) {
        System.out.println("SMS to [" + contact + "]: " + message);
    }
}

// ======================== OTP GENERATOR ========================

class OtpGenerator {
    private static final Random RANDOM = new Random();

    static String generate() {
        return String.format("%06d", RANDOM.nextInt(999999));
    }
}

// ======================== SERVICE (ORCHESTRATOR) ========================

// Analogous to ParkingService
class LockerService {
    LockerSystem lockerSystem;
    LockerAssignmentStrategy assignmentStrategy;
    NotificationService notificationService;
    Map<String, Order> orders = new HashMap<>();

    LockerService(LockerSystem lockerSystem, LockerAssignmentStrategy assignmentStrategy,
                  NotificationService notificationService) {
        this.lockerSystem = lockerSystem;
        this.assignmentStrategy = assignmentStrategy;
        this.notificationService = notificationService;
    }

    // Delivery agent drops off a package → returns Order with OTP
    Order deliverPackage(Package pkg) {
        LockerAssignmentResult result = assignmentStrategy
                .assignCompartment(lockerSystem.locations, pkg.size);

        if (result == null) {
            throw new RuntimeException("No locker compartment available for size: " + pkg.size);
        }

        result.compartment.assignPackage(pkg);

        String otp = OtpGenerator.generate();
        String orderId = UUID.randomUUID().toString();

        Order order = new Order(orderId, pkg, result.compartment, result.location, otp);
        orders.put(orderId, order);

        // Notify customer
        notificationService.notify(pkg.recipientContact,
                "Your package " + pkg.packageId + " is at locker " + result.location.address
                        + ", compartment " + result.compartment.compartmentId
                        + ". OTP: " + otp + ". Pick up within 3 days.");

        return order;
    }

    // Customer picks up with OTP verification
    Order pickUpPackage(String orderId, String otp) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new RuntimeException("Order not found: " + orderId);
        }

        if (order.status == OrderStatus.PICKED_UP) {
            throw new RuntimeException("Package already picked up");
        }

        if (order.status == OrderStatus.EXPIRED) {
            throw new RuntimeException("Order expired. Package returned to warehouse.");
        }

        if (!order.otp.equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        // Release compartment
        order.compartment.release();
        order.location.returnCompartment(order.compartment);
        order.status = OrderStatus.PICKED_UP;

        notificationService.notify(order.pkg.recipientContact,
                "Package " + order.pkg.packageId + " picked up successfully.");

        return order;
    }

    // Called periodically to expire stale orders (analogous to a cleanup job)
    void expireStaleOrders() {
        long now = System.currentTimeMillis();
        for (Order order : orders.values()) {
            if (order.status == OrderStatus.DELIVERED && now > order.expiryTime) {
                order.compartment.release();
                order.location.returnCompartment(order.compartment);
                order.status = OrderStatus.EXPIRED;

                notificationService.notify(order.pkg.recipientContact,
                        "Your package " + order.pkg.packageId
                                + " has expired and will be returned to the warehouse.");
            }
        }
    }

}




