package com.example.LLD.FlipkartLLD.OrderInventory.service;

import com.example.LLD.FlipkartLLD.OrderInventory.entity.Order;
import com.example.LLD.FlipkartLLD.OrderInventory.entity.Seller;
import com.example.LLD.FlipkartLLD.OrderInventory.repository.OrderRepository;
import com.example.LLD.FlipkartLLD.OrderInventory.repository.SellerRepository;

import java.util.List;

/**
 * Thread-safe order & inventory management service.
 *
 * Thread safety approach:
 * - ConcurrentHashMap for all repositories (thread-safe reads/writes)
 * - AtomicInteger + CAS loop for inventory deduction (lock-free, no race condition)
 * - No shared mutable state beyond what's in ConcurrentHashMap/AtomicInteger
 */
public class OrderInventoryService {
    private final SellerRepository sellerRepo;
    private final OrderRepository orderRepo;
    private int productsCount;

    public OrderInventoryService(SellerRepository sellerRepo, OrderRepository orderRepo) {
        this.sellerRepo = sellerRepo;
        this.orderRepo = orderRepo;
    }

    // --------- INIT ---------

    public void init(int productsCount) {
        this.productsCount = productsCount;
    }

    // --------- CREATE SELLER ---------

    public void createSeller(String sellerId, List<String> serviceablePincodes, List<String> paymentModes) {
        sellerRepo.add(new Seller(sellerId, serviceablePincodes, paymentModes));
    }

    // --------- ADD INVENTORY ---------

    public String addInventory(int productId, String sellerId, int delta) {
        Seller seller = sellerRepo.get(sellerId);
        if (seller == null) return "seller not found";
        seller.addInventory(productId, delta);
        return "inventory added";
    }

    // --------- GET INVENTORY ---------

    public int getInventory(int productId, String sellerId) {
        Seller seller = sellerRepo.get(sellerId);
        if (seller == null) return 0;
        return seller.getInventory(productId);
    }

    // --------- CREATE ORDER ---------

    /**
     * Validates in order: pincode → payment → inventory.
     * Inventory deduction is atomic via CAS (no locks needed).
     */
    public String createOrder(String orderId, String destinationPincode, String sellerId,
                              int productId, int productCount, String paymentMode) {
        Seller seller = sellerRepo.get(sellerId);

        // Validation order matters
        if (!seller.canServicePincode(destinationPincode)) return "pincode unserviceable";
        if (!seller.supportsPayment(paymentMode)) return "payment mode not supported";
        if (!seller.tryDeductInventory(productId, productCount)) return "insufficient product inventory";

        // All checks passed, inventory already deducted atomically — create order
        Order order = new Order(orderId, destinationPincode, sellerId, productId, productCount, paymentMode);
        orderRepo.add(order);

        return "order placed";
    }
}

