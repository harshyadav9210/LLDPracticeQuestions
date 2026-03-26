package com.example.LLD.FlipkartLLD.BillingSystem;

/*
 * Billing & Discounts System — E-Commerce
 *
 * Entities:  Customer, Bill
 * Enums:     BillState, CustomerLevel
 * Pattern:   Strategy (DiscountStrategy → PercentageDiscount, FlatDiscount, RedeemDiscount)
 * Service:   BillingService (orchestrator — createBill, applyDiscount, payBill)
 *
 * Discount computation order (deterministic):
 *   1. Percentage (highest of P10/P20)   — applied on subtotal
 *   2. FLAT100 (if subtotal >= 500)      — flat deduction
 *   3. REDEEM (customer points)          — capped at 20% of payable-after-step-2
 */

import java.util.*;

public class BillingSystemApp {
    public static void main(String[] args) {
        BillingService service = new BillingService();

        // === Example 1: Basic bill + percentage discount + payment earns points ===
        System.out.println("=== Example 1 ===");
        System.out.println("createBill  -> " + service.createBill("C1", List.of("book|200|1", "pen|10|5")));   // B1
        System.out.println("P10         -> " + service.applyDiscount("B1", "P10"));       // 225
        System.out.println("FLAT100     -> " + service.applyDiscount("B1", "FLAT100"));   // 225  (subtotal < 500)
        System.out.println("payBill     -> " + service.payBill("B1", 225));
        // PAID|final=225|pointsEarned=2|totalPoints=2|level=BRONZE

        // === Example 2: Multiple discounts including REDEEM ===
        System.out.println("\n=== Example 2 ===");
        System.out.println("createBill  -> " + service.createBill("C1", List.of("shoes|600|1", "tshirt|200|2")));  // B2
        System.out.println("P20         -> " + service.applyDiscount("B2", "P20"));       // 800
        System.out.println("FLAT100     -> " + service.applyDiscount("B2", "FLAT100"));   // 700
        System.out.println("REDEEM      -> " + service.applyDiscount("B2", "REDEEM"));    // 698
        System.out.println("payBill     -> " + service.payBill("B2", 698));
        // PAID|final=698|pointsEarned=6|totalPoints=6|level=BRONZE

        // === Example 3: Invalid payment ===
        System.out.println("\n=== Example 3 ===");
        System.out.println("createBill  -> " + service.createBill("C2", List.of("mouse|499|1")));  // B3
        System.out.println("P10         -> " + service.applyDiscount("B3", "P10"));       // 450
        System.out.println("payBill 449 -> " + service.payBill("B3", 449));               // ERROR

        // === Edge cases ===
        System.out.println("\n=== Edge Cases ===");
        System.out.println("Idempotent P10      -> " + service.applyDiscount("B3", "P10"));     // 450 (no change)
        System.out.println("Paid bill pay       -> " + service.payBill("B1", 225));             // ERROR
        System.out.println("Paid bill discount  -> " + service.applyDiscount("B1", "P20"));     // -1
        System.out.println("Unknown code        -> " + service.applyDiscount("B3", "BOGUS"));   // 450 (ignored)
        System.out.println("Invalid bill        -> " + service.applyDiscount("B999", "P10"));   // -1
        System.out.println("Invalid createBill  -> " + service.createBill("", List.of("a|1|1")));  // ERROR
        System.out.println("Bad cart format     -> " + service.createBill("C3", List.of("bad")));   // ERROR

        // === P10 + P20 → only P20 effective ===
        System.out.println("\n=== P10 + P20 highest wins ===");
        System.out.println("createBill  -> " + service.createBill("C5", List.of("laptop|1000|1")));
        System.out.println("P10         -> " + service.applyDiscount("B4", "P10"));  // 900
        System.out.println("P20         -> " + service.applyDiscount("B4", "P20"));  // 800 (P20 overrides P10)

        // === Large order with all discounts → level progression ===
        System.out.println("\n=== Level progression to SILVER ===");
        service.createBill("C9", List.of("item|50000|1"));           // B5, subtotal=50000
        service.applyDiscount("B5", "P10");                          // 45000
        service.applyDiscount("B5", "FLAT100");                      // 44900
        String receipt = service.payBill("B5", 44900);
        System.out.println("payBill     -> " + receipt);
        // pointsEarned = 449, totalPoints = 449 → SILVER
    }
}


// ========================= ENUMS =========================

enum BillState { OPEN, PAID }

enum CustomerLevel {
    BRONZE(0, 99),
    SILVER(100, 499),
    GOLD(500, 1999),
    PLATINUM(2000, Long.MAX_VALUE);

    private final long minPoints;
    private final long maxPoints;

    CustomerLevel(long min, long max) {
        this.minPoints = min;
        this.maxPoints = max;
    }

    static CustomerLevel fromPoints(long points) {
        for (CustomerLevel level : values()) {
            if (points >= level.minPoints && points <= level.maxPoints) return level;
        }
        return BRONZE;
    }
}


// ========================= ENTITIES =========================

class Customer {
    private final String id;
    private long points;

    Customer(String id) {
        this.id = id;
        this.points = 0;
    }

    String getId()              { return id; }
    long getPoints()            { return points; }
    CustomerLevel getLevel()    { return CustomerLevel.fromPoints(points); }

    void addPoints(long pts)    { this.points += pts; }
    void deductPoints(long pts) { this.points -= pts; }
}

class Bill {
    private final String id;
    private final String customerId;
    private final long subtotal;
    private BillState state;
    private final Set<String> appliedDiscounts;

    Bill(String id, String customerId, long subtotal) {
        this.id = id;
        this.customerId = customerId;
        this.subtotal = subtotal;
        this.state = BillState.OPEN;
        this.appliedDiscounts = new LinkedHashSet<>();
    }

    String getId()                      { return id; }
    String getCustomerId()              { return customerId; }
    long getSubtotal()                  { return subtotal; }
    boolean isOpen()                    { return state == BillState.OPEN; }
    Set<String> getAppliedDiscounts()   { return Collections.unmodifiableSet(appliedDiscounts); }

    void markPaid()                     { this.state = BillState.PAID; }
    boolean addDiscount(String code)    { return appliedDiscounts.add(code); } // Set → idempotent
}


// ========================= DISCOUNT STRATEGY =========================

interface DiscountStrategy {
    /**
     * @param subtotal         original bill subtotal (immutable)
     * @param currentPayable   payable amount at this stage of the pipeline
     * @param customer         customer (needed for REDEEM to check points)
     * @return discount amount to subtract (>= 0)
     */
    long computeDiscount(long subtotal, long currentPayable, Customer customer);
}

class PercentageDiscount implements DiscountStrategy {
    private final int percent;

    PercentageDiscount(int percent) { this.percent = percent; }

    int getPercent() { return percent; }

    @Override
    public long computeDiscount(long subtotal, long currentPayable, Customer customer) {
        return (subtotal * percent) / 100;   // floor via integer division
    }
}

class FlatDiscount implements DiscountStrategy {
    private final long amount;
    private final long minSubtotal;

    FlatDiscount(long amount, long minSubtotal) {
        this.amount = amount;
        this.minSubtotal = minSubtotal;
    }

    @Override
    public long computeDiscount(long subtotal, long currentPayable, Customer customer) {
        return subtotal >= minSubtotal ? amount : 0;
    }
}

class RedeemDiscount implements DiscountStrategy {
    @Override
    public long computeDiscount(long subtotal, long currentPayable, Customer customer) {
        long redeemCap = (currentPayable * 20) / 100;          // 20% cap, floor
        return Math.min(customer.getPoints(), redeemCap);       // can't exceed available points
    }
}


// ========================= SERVICE =========================

class BillingService {
    private final Map<String, Customer> customers = new HashMap<>();
    private final Map<String, Bill> bills = new LinkedHashMap<>();
    private int billCounter = 0;

    // Strategy registry — easy to extend with new discount types
    private static final Map<String, DiscountStrategy> STRATEGIES = Map.of(
            "P10",     new PercentageDiscount(10),
            "P20",     new PercentageDiscount(20),
            "FLAT100", new FlatDiscount(100, 500),
            "REDEEM",  new RedeemDiscount()
    );

    private Customer getOrCreateCustomer(String customerId) {
        return customers.computeIfAbsent(customerId, Customer::new);
    }

    // --------- CREATE BILL ---------

    String createBill(String customerId, List<String> cartItems) {
        if (customerId == null || customerId.isEmpty()) return "ERROR";
        if (cartItems == null || cartItems.isEmpty()) return "ERROR";

        long subtotal = 0;
        for (String item : cartItems) {
            if (item == null) return "ERROR";
            String[] parts = item.split("\\|", -1);
            if (parts.length != 3) return "ERROR";
            if (parts[0].isEmpty()) return "ERROR";

            long unitPrice;
            int quantity;
            try {
                unitPrice = Long.parseLong(parts[1]);
                quantity = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                return "ERROR";
            }
            if (unitPrice < 0 || quantity <= 0) return "ERROR";

            subtotal += unitPrice * (long) quantity;
        }

        getOrCreateCustomer(customerId);
        String billId = "B" + (++billCounter);
        bills.put(billId, new Bill(billId, customerId, subtotal));
        return billId;
    }

    // --------- APPLY DISCOUNT ---------

    long applyDiscount(String billId, String discountCode) {
        Bill bill = bills.get(billId);
        if (bill == null || !bill.isOpen()) return -1;

        if (STRATEGIES.containsKey(discountCode)) {
            bill.addDiscount(discountCode);    // idempotent — Set ignores duplicates
        }
        // unknown code → ignored, return current payable unchanged

        return computePayable(bill);
    }

    // --------- PAY BILL ---------

    String payBill(String billId, long amountPaid) {
        Bill bill = bills.get(billId);
        if (bill == null || !bill.isOpen()) return "ERROR";

        long payable = computePayable(bill);
        if (amountPaid != payable) return "ERROR";

        Customer customer = customers.get(bill.getCustomerId());

        // 1. Mark paid
        bill.markPaid();

        // 2. Deduct redeemed points (only on successful payment)
        if (bill.getAppliedDiscounts().contains("REDEEM")) {
            long redeemAmount = STRATEGIES.get("REDEEM")
                    .computeDiscount(bill.getSubtotal(), computePayableBeforeRedeem(bill), customer);
            customer.deductPoints(redeemAmount);
        }

        // 3. Earn new points
        long pointsEarned = payable / 100;
        customer.addPoints(pointsEarned);

        // 4. Build receipt
        return "PAID|final=" + payable
                + "|pointsEarned=" + pointsEarned
                + "|totalPoints=" + customer.getPoints()
                + "|level=" + customer.getLevel();
    }

    // --------- DISCOUNT PIPELINE ---------

    /**
     * Computes payable BEFORE the REDEEM step (used for redeem-cap calculation).
     */
    private long computePayableBeforeRedeem(Bill bill) {
        long subtotal = bill.getSubtotal();
        long payable = subtotal;
        Set<String> codes = bill.getAppliedDiscounts();
        Customer customer = customers.get(bill.getCustomerId());

        // Step 1 — Effective percentage discount (highest wins)
        DiscountStrategy pctStrategy = null;
        if (codes.contains("P20"))      pctStrategy = STRATEGIES.get("P20");
        else if (codes.contains("P10")) pctStrategy = STRATEGIES.get("P10");

        if (pctStrategy != null) {
            payable -= pctStrategy.computeDiscount(subtotal, payable, customer);
        }

        // Step 2 — Flat discount
        if (codes.contains("FLAT100")) {
            payable -= STRATEGIES.get("FLAT100").computeDiscount(subtotal, payable, customer);
        }

        return Math.max(0, payable);
    }

    /**
     * Full payable computation: percentage → flat → redeem.
     */
    private long computePayable(Bill bill) {
        long payable = computePayableBeforeRedeem(bill);

        // Step 3 — Redeem customer points
        if (bill.getAppliedDiscounts().contains("REDEEM")) {
            Customer customer = customers.get(bill.getCustomerId());
            payable -= STRATEGIES.get("REDEEM").computeDiscount(bill.getSubtotal(), payable, customer);
        }

        return Math.max(0, payable);
    }
}

