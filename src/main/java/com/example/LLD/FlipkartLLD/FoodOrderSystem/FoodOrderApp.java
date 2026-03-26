package com.example.LLD.FlipkartLLD.FoodOrderSystem;

/*
 * Food Order Management System
 *
 * Entities:  Restaurant, Order
 * Enums:     OrderStatus
 * Pattern:   Strategy (RestaurantSelectionStrategy → LowestTotalPrice, MaxRemainingCapacity)
 * Service:   FoodCart (processCommands, getRestaurantItemCounts, getDispatchedOrders)
 *
 * Key design:
 *   - Commands parsed with original index, stable-sorted by timestamp, executed in order
 *   - Results written back to original positions
 *   - Strategy pattern for restaurant selection with multi-level tie-breaking
 */

import java.util.*;

public class FoodOrderApp {
    public static void main(String[] args) {
        FoodCart foodCart = new FoodCart();

        // === Example 1: Commands in random timestamp order ===
        System.out.println("=== processCommands ===");
        List<String> outputs = foodCart.processCommands(List.of(
                "200|PLACE_ORDER|O1|C1|LOWEST_TOTAL_PRICE|burger,pizza",
                "100|ADD_RESTAURANT|R1|2|burger:120,pizza:200",
                "150|ADD_RESTAURANT|R2|1|burger:110,pizza:220",
                "210|PLACE_ORDER|O2|C2|LOWEST_TOTAL_PRICE|burger",
                "220|DISPATCH_ORDER|O1",
                "205|UPDATE_MENU|R2|pizza:180",
                "230|PLACE_ORDER|O3|C3|LOWEST_TOTAL_PRICE|pizza"
        ));
        for (int i = 0; i < outputs.size(); i++) {
            System.out.println("[" + i + "] " + outputs.get(i));
        }
        // Expected: ACCEPTED, OK, OK, ACCEPTED, DISPATCHED, OK, ACCEPTED

        // === Example 2: Items served per restaurant ===
        System.out.println("\n=== getRestaurantItemCounts ===");
        foodCart.getRestaurantItemCounts().forEach(System.out::println);
        // Expected: R1|burger|1, R1|pizza|1

        // === Example 3: Dispatched orders for R1 ===
        System.out.println("\n=== getDispatchedOrders(R1) ===");
        foodCart.getDispatchedOrders("R1").forEach(System.out::println);
        // Expected: 220|O1|C1|burger,pizza

        // === Edge cases ===
        System.out.println("\n=== Edge Cases ===");
        FoodCart fc2 = new FoodCart();
        List<String> edgeOutputs = fc2.processCommands(List.of(
                "10|ADD_RESTAURANT|R1|2|burger:100,pizza:200",
                "11|ADD_RESTAURANT|R1|3|pasta:150",                         // duplicate
                "20|PLACE_ORDER|O1|C1|LOWEST_TOTAL_PRICE|burger",
                "30|PLACE_ORDER|O2|C2|BOGUS_STRATEGY|burger",              // invalid strategy
                "40|DISPATCH_ORDER|O1",
                "50|DISPATCH_ORDER|O1",                                     // already dispatched
                "60|DISPATCH_ORDER|O999",                                   // invalid order
                "70|UPDATE_MENU|R999|burger:50",                            // restaurant not found
                "80|PLACE_ORDER|O3|C3|LOWEST_TOTAL_PRICE|sushi"            // item not on menu
        ));
        for (int i = 0; i < edgeOutputs.size(); i++) {
            System.out.println("[" + i + "] " + edgeOutputs.get(i));
        }
        // Expected: OK, RESTAURANT_ALREADY_EXISTS, ACCEPTED, INVALID_STRATEGY,
        //           DISPATCHED, ALREADY_DISPATCHED, INVALID_ORDER, RESTAURANT_NOT_FOUND, REJECTED

        // === MAX_REMAINING_CAPACITY strategy ===
        System.out.println("\n=== MAX_REMAINING_CAPACITY ===");
        FoodCart fc3 = new FoodCart();
        List<String> capOutputs = fc3.processCommands(List.of(
                "10|ADD_RESTAURANT|R1|3|burger:120",
                "11|ADD_RESTAURANT|R2|5|burger:130",
                "20|PLACE_ORDER|O1|C1|MAX_REMAINING_CAPACITY|burger"
        ));
        capOutputs.forEach(System.out::println);
        // R2 has higher capacity (5 vs 3) → chosen even though price is higher
    }
}


// ========================= ENUMS =========================

enum OrderStatus { OPEN, DISPATCHED }


// ========================= ENTITIES =========================

class Restaurant {
    private final String id;
    private final int capacity;
    private final Map<String, Long> menu;       // itemName → price
    private int openOrders;
    private final Map<String, Integer> itemsServed;     // itemName → count (only dispatched)
    private final List<Order> dispatchedOrders;          // in dispatch order

    Restaurant(String id, int capacity, Map<String, Long> menu) {
        this.id = id;
        this.capacity = capacity;
        this.menu = menu;
        this.openOrders = 0;
        this.itemsServed = new TreeMap<>();
        this.dispatchedOrders = new ArrayList<>();
    }

    String getId()                          { return id; }
    Map<String, Long> getMenu()             { return menu; }
    int getRemainingCapacity()              { return capacity - openOrders; }
    Map<String, Integer> getItemsServed()   { return itemsServed; }
    List<Order> getDispatchedOrders()       { return dispatchedOrders; }

    boolean hasAllItems(List<String> items) {
        for (String item : items) {
            if (!menu.containsKey(item)) return false;
        }
        return true;
    }

    long computeTotal(List<String> items) {
        long total = 0;
        for (String item : items) {
            total += menu.get(item);
        }
        return total;
    }

    void incrementOpenOrders() { openOrders++; }
    void decrementOpenOrders() { openOrders--; }

    void recordDispatch(Order order) {
        for (String item : order.getItems()) {
            itemsServed.merge(item, 1, Integer::sum);
        }
        dispatchedOrders.add(order);
    }
}

class Order {
    private final String id;
    private final String customerId;
    private final String restaurantId;
    private final List<String> items;
    private OrderStatus status;
    private long dispatchTimestamp;

    Order(String id, String customerId, String restaurantId, List<String> items) {
        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.items = items;
        this.status = OrderStatus.OPEN;
    }

    String getId()              { return id; }
    String getCustomerId()      { return customerId; }
    String getRestaurantId()    { return restaurantId; }
    List<String> getItems()     { return items; }
    boolean isDispatched()      { return status == OrderStatus.DISPATCHED; }
    long getDispatchTimestamp()  { return dispatchTimestamp; }

    void markDispatched(long timestamp) {
        this.status = OrderStatus.DISPATCHED;
        this.dispatchTimestamp = timestamp;
    }
}


// ========================= STRATEGY =========================

interface RestaurantSelectionStrategy {
    Restaurant select(List<Restaurant> eligible, List<String> items);
}

/**
 * Primary: lowest total price.
 * Tie-break 1: higher remaining capacity.
 * Tie-break 2: lexicographically smaller restaurantId.
 */
class LowestTotalPriceStrategy implements RestaurantSelectionStrategy {
    @Override
    public Restaurant select(List<Restaurant> eligible, List<String> items) {
        Restaurant best = null;
        for (Restaurant r : eligible) {
            if (best == null || compare(r, best, items) < 0) {
                best = r;
            }
        }
        return best;
    }

    private int compare(Restaurant a, Restaurant b, List<String> items) {
        long totalA = a.computeTotal(items);
        long totalB = b.computeTotal(items);
        if (totalA != totalB) return Long.compare(totalA, totalB);
        int remA = a.getRemainingCapacity();
        int remB = b.getRemainingCapacity();
        if (remA != remB) return Integer.compare(remB, remA);       // higher capacity first
        return a.getId().compareTo(b.getId());
    }
}

/**
 * Primary: highest remaining capacity.
 * Tie-break 1: lower total price.
 * Tie-break 2: lexicographically smaller restaurantId.
 */
class MaxRemainingCapacityStrategy implements RestaurantSelectionStrategy {
    @Override
    public Restaurant select(List<Restaurant> eligible, List<String> items) {
        Restaurant best = null;
        for (Restaurant r : eligible) {
            if (best == null || compare(r, best, items) < 0) {
                best = r;
            }
        }
        return best;
    }

    private int compare(Restaurant a, Restaurant b, List<String> items) {
        int remA = a.getRemainingCapacity();
        int remB = b.getRemainingCapacity();
        if (remA != remB) return Integer.compare(remB, remA);       // higher capacity first
        long totalA = a.computeTotal(items);
        long totalB = b.computeTotal(items);
        if (totalA != totalB) return Long.compare(totalA, totalB);
        return a.getId().compareTo(b.getId());
    }
}


// ========================= COMMAND HELPER =========================

class ParsedCommand {
    final long timestamp;
    final String type;
    final String[] parts;
    final int originalIndex;

    ParsedCommand(String raw, int originalIndex) {
        this.parts = raw.split("\\|");
        this.timestamp = Long.parseLong(parts[0]);
        this.type = parts[1];
        this.originalIndex = originalIndex;
    }
}


// ========================= SERVICE =========================

class FoodCart {
    private final Map<String, Restaurant> restaurants = new HashMap<>();
    private final Map<String, Order> orders = new LinkedHashMap<>();

    // Strategy registry — add new strategies here without modifying existing code
    private static final Map<String, RestaurantSelectionStrategy> STRATEGIES = Map.of(
            "LOWEST_TOTAL_PRICE",    new LowestTotalPriceStrategy(),
            "MAX_REMAINING_CAPACITY", new MaxRemainingCapacityStrategy()
    );

    // --------- PROCESS COMMANDS (sort by timestamp, return in original order) ---------

    List<String> processCommands(List<String> commands) {
        if (commands == null || commands.isEmpty()) return new ArrayList<>();

        // Parse and remember original positions
        List<ParsedCommand> parsed = new ArrayList<>();
        for (int i = 0; i < commands.size(); i++) {
            parsed.add(new ParsedCommand(commands.get(i), i));
        }

        // Stable sort by timestamp (same-timestamp commands keep input order)
        parsed.sort((ParsedCommand a, ParsedCommand b) -> Long.compare(a.timestamp, b.timestamp));

        // Execute in timestamp order, write results to original positions
        String[] results = new String[commands.size()];
        for (ParsedCommand cmd : parsed) {
            results[cmd.originalIndex] = execute(cmd);
        }

        return Arrays.asList(results);
    }

    private String execute(ParsedCommand cmd) {
        return switch (cmd.type) {
            case "ADD_RESTAURANT"   -> addRestaurant(cmd);
            case "UPDATE_MENU"      -> updateMenu(cmd);
            case "PLACE_ORDER"      -> placeOrder(cmd);
            case "DISPATCH_ORDER"   -> dispatchOrder(cmd);
            default                 -> "INVALID_COMMAND";
        };
    }

    // --------- ADD RESTAURANT ---------

    private String addRestaurant(ParsedCommand cmd) {
        // timestamp|ADD_RESTAURANT|restaurantId|capacity|menu
        String restaurantId = cmd.parts[2];
        if (restaurants.containsKey(restaurantId)) return "RESTAURANT_ALREADY_EXISTS";

        int capacity = Integer.parseInt(cmd.parts[3]);
        Map<String, Long> menu = parseMenu(cmd.parts[4]);
        restaurants.put(restaurantId, new Restaurant(restaurantId, capacity, menu));
        return "OK";
    }

    // --------- UPDATE MENU ---------

    private String updateMenu(ParsedCommand cmd) {
        // timestamp|UPDATE_MENU|restaurantId|menuUpdates
        String restaurantId = cmd.parts[2];
        Restaurant restaurant = restaurants.get(restaurantId);
        if (restaurant == null) return "RESTAURANT_NOT_FOUND";

        for (String entry : cmd.parts[3].split(",")) {
            String[] kv = entry.split(":");
            String itemName = kv[0];
            long price = Long.parseLong(kv[1]);

            if (price < 0) restaurant.getMenu().remove(itemName);
            else            restaurant.getMenu().put(itemName, price);
        }
        return "OK";
    }

    // --------- PLACE ORDER ---------

    private String placeOrder(ParsedCommand cmd) {
        // timestamp|PLACE_ORDER|orderId|customerId|strategy|items
        String orderId = cmd.parts[2];
        String customerId = cmd.parts[3];
        String strategyName = cmd.parts[4];
        List<String> items = List.of(cmd.parts[5].split(","));

        RestaurantSelectionStrategy strategy = STRATEGIES.get(strategyName);
        if (strategy == null) return "INVALID_STRATEGY";

        // Find eligible restaurants: has all items AND has capacity
        List<Restaurant> eligible = new ArrayList<>();
        for (Restaurant r : restaurants.values()) {
            if (r.getRemainingCapacity() > 0 && r.hasAllItems(items)) {
                eligible.add(r);
            }
        }
        if (eligible.isEmpty()) return "REJECTED";

        // Select best restaurant via strategy
        Restaurant chosen = strategy.select(eligible, items);

        // Create order and reserve capacity
        Order order = new Order(orderId, customerId, chosen.getId(), items);
        orders.put(orderId, order);
        chosen.incrementOpenOrders();

        return "ACCEPTED";
    }

    // --------- DISPATCH ORDER ---------

    private String dispatchOrder(ParsedCommand cmd) {
        // timestamp|DISPATCH_ORDER|orderId
        String orderId = cmd.parts[2];
        Order order = orders.get(orderId);

        if (order == null) return "INVALID_ORDER";
        if (order.isDispatched()) return "ALREADY_DISPATCHED";

        // Mark dispatched, free capacity, record served items
        order.markDispatched(cmd.timestamp);

        Restaurant restaurant = restaurants.get(order.getRestaurantId());
        restaurant.decrementOpenOrders();
        restaurant.recordDispatch(order);

        return "DISPATCHED";
    }

    // --------- QUERY: Items served per restaurant (sorted lexicographically) ---------

    List<String> getRestaurantItemCounts() {
        List<String> result = new ArrayList<>();
        for (Restaurant r : restaurants.values()) {
            for (Map.Entry<String, Integer> entry : r.getItemsServed().entrySet()) {
                result.add(r.getId() + "|" + entry.getKey() + "|" + entry.getValue());
            }
        }
        Collections.sort(result);   // lexicographic ascending
        return result;
    }

    // --------- QUERY: Dispatched orders for a restaurant (in dispatch order) ---------

    List<String> getDispatchedOrders(String restaurantId) {
        Restaurant restaurant = restaurants.get(restaurantId);
        if (restaurant == null) return new ArrayList<>();

        List<String> result = new ArrayList<>();
        for (Order order : restaurant.getDispatchedOrders()) {
            result.add(order.getDispatchTimestamp()
                    + "|" + order.getId()
                    + "|" + order.getCustomerId()
                    + "|" + String.join(",", order.getItems()));
        }
        return result;
    }

    // --------- HELPER ---------

    private Map<String, Long> parseMenu(String menuStr) {
        Map<String, Long> menu = new HashMap<>();
        for (String entry : menuStr.split(",")) {
            String[] kv = entry.split(":");
            menu.put(kv[0], Long.parseLong(kv[1]));
        }
        return menu;
    }
}

