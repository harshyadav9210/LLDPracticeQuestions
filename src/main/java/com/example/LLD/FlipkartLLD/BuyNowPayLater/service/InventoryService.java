package com.example.LLD.FlipkartLLD.BuyNowPayLater.service;

import com.example.LLD.FlipkartLLD.BuyNowPayLater.entity.Product;
import com.example.LLD.FlipkartLLD.BuyNowPayLater.repository.InventoryRepository;

import java.util.List;
import java.util.Map;

public class InventoryService {
    private final InventoryRepository inventoryRepo;

    public InventoryService(InventoryRepository inventoryRepo) {
        this.inventoryRepo = inventoryRepo;
    }

    public void seedInventory(List<String> inventoryLines) {
        for (String line : inventoryLines) {
            String[] parts = line.split(",", 3);
            String name = parts[0];
            int count = Integer.parseInt(parts[1]);
            long price = Long.parseLong(parts[2]);
            inventoryRepo.addOrMerge(name, count, price);
        }
    }

    public List<String> viewInventory() {
        return inventoryRepo.viewAll();
    }

    /** Check all items exist with sufficient stock. Returns false if any item is invalid. */
    public boolean validateStock(Map<String, Integer> items) {
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            Product product = inventoryRepo.get(entry.getKey());
            if (product == null || product.getCount() < entry.getValue()) return false;
        }
        return true;
    }

    /** Compute total price for the given items. */
    public long computeTotal(Map<String, Integer> items) {
        long total = 0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            Product product = inventoryRepo.get(entry.getKey());
            total += product.getPrice() * entry.getValue();
        }
        return total;
    }

    /** Deduct stock after a successful purchase. */
    public void deductStock(Map<String, Integer> items) {
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            inventoryRepo.deduct(entry.getKey(), entry.getValue());
        }
    }
}

