package com.example.LLD.VendingMachine;


import java.util.HashMap;

public class VendingMachineApp {
    public static void main(String[] args){
        VendingMachine machine = new VendingMachine();
        machine.addStock("Coke", 10);
        machine.addStock("Pepsi", 10);
        machine.addStock("ThumbsUp", 10);

        machine.getInventory().setPrice("Coke", 50.0);
        machine.getInventory().setPrice("Pepsi", 45.0);
        machine.getInventory().setPrice("ThumbsUp", 40.0);

        System.out.println("=== Scenario 1: Successful Purchase ===");
        machine.getVendingState().selectProduct("Coke");
        machine.getVendingState().insertMoney(60.0);
        machine.getVendingState().dispense();
        System.out.println("Balance: " + machine.getBalance());
        System.out.println("Coke Stock: " + machine.getStock("Coke"));

    }
}


class VendingMachine {
    private VendingState vendingState;
    private final Inventory inventory;
    private String selectedProductId;
    private Double balance;

    public VendingMachine() {
        this.vendingState = new IdleState(this);
        this.inventory = new Inventory();
        balance = 0.0;
    }

    public VendingState getVendingState(){
        return vendingState;
    }


    public void setState(VendingState state){
        this.vendingState = state;
    }

    public Inventory getInventory(){
        return inventory;
    }

    public Integer getStock(String productId){
        return inventory.getStock(productId);
    }

    public Double getPrice(String productId){
        return inventory.getPrice(productId);
    }

    public void addStock(String productId, Integer quantity){
        inventory.addStock(productId, quantity);
    }

    public void resetTransaction() {
        this.selectedProductId = null;
        this.balance =0.0;
    }

    public void setSelectedProductId(String productId){
        this.selectedProductId = productId;
    }

    public void addBalance(Double money){
        this.balance += money;
    }

    public String getSelectedProductId(){
        return this.selectedProductId;
    }

    public Double getBalance(){
        return this.balance;
    }

}

interface VendingState{
    void selectProduct(String productId);
    void insertMoney(Double money);
    void cancel();
    void dispense();
    void refund();
    void restock(String productId, int quantity);
}

class Inventory{
    private final HashMap<String, Integer> stockMap = new HashMap<>();
    private final HashMap<String, Double> priceMap = new HashMap<>();

    void setPrice(String productId, Double price){
        priceMap.put(productId, price);
    }

    void addProduct(String productId, int quantity){
        stockMap.put(productId, quantity);
    }

    void addStock(String productId, int quantity){
        stockMap.put(productId, stockMap.getOrDefault(productId,0) + quantity);
    }

    Integer getStock(String productId){
        return stockMap.getOrDefault(productId,0);
    }

    Double getPrice(String productId){
        return priceMap.getOrDefault(productId,0.0);
    }

    void removeStock(String productId){
        stockMap.put(productId, Math.max(0, getStock(productId)-1));
    }

}

class IdleState implements VendingState{

    private final VendingMachine machine;

    public IdleState(VendingMachine machine) {
        this.machine = machine;
    }

    @Override
    public void selectProduct(String productId) {
        if(machine.getStock(productId) == 0){
            machine.setState(new OutOfStockState(machine));
        }else{
            machine.setSelectedProductId(productId);
            machine.setState(new HasSelectionState(machine));
        }
    }
    @Override
    public void insertMoney(Double money) {}
    @Override
    public void cancel() {}
    @Override
    public void dispense() {}
    @Override
    public void refund() {}
    @Override
    public void restock(String productId, int quantity) {
        machine.addStock(productId, quantity);
    }
}

class OutOfStockState implements VendingState{
    private final VendingMachine machine;
    public OutOfStockState(VendingMachine machine) {
        this.machine = machine;
    }

    @Override
    public void selectProduct(String productId){}
    @Override
    public void insertMoney(Double money) {}
    @Override
    public void cancel() {
        machine.resetTransaction();
        machine.setState(new IdleState(machine));
    }
    @Override
    public void dispense() {}
    @Override
    public void refund() {}
    @Override
    public void restock(String productId, int quantity) {}
}

class HasSelectionState implements VendingState{
    private final VendingMachine machine;
    public HasSelectionState(VendingMachine machine) {
        this.machine = machine;
    }

    @Override
    public void selectProduct(String productId){
        if(machine.getStock(productId) == 0){
            machine.setState(new HasMoneyState(machine));
        }else{
            machine.setSelectedProductId(productId);
        }
    }
    @Override
    public void insertMoney(Double money) {
        machine.addBalance(money);
        machine.setState(new HasMoneyState(machine));
    }
    @Override
    public void cancel() {
        machine.resetTransaction();
        machine.setState(new IdleState(machine));
    }
    @Override
    public void dispense() {}
    @Override
    public void refund() {}
    @Override
    public void restock(String productId, int quantity) {}
}

class HasMoneyState implements VendingState{
    private final VendingMachine machine;
    public HasMoneyState(VendingMachine machine) {
        this.machine = machine;
    }

    @Override
    public void selectProduct(String productId){
        if(machine.getStock(productId) == 0){
            machine.setState(new OutOfStockState(machine));
        }else{
            machine.setSelectedProductId(productId);
        }
    }
    @Override
    public void insertMoney(Double money) {
        machine.addBalance(money);
    }
    @Override
    public void cancel() {
        machine.resetTransaction();
        machine.setState(new IdleState(machine));
    }
    @Override
    public void dispense() {
        String productId = machine.getSelectedProductId();
        double price = machine.getPrice(productId);
        if(machine.getBalance() < price){
            machine.setState(new IdleState(machine));
        }else{
            machine.addBalance(-price);
            machine.getInventory().removeStock(productId);
            machine.resetTransaction();
            machine.setState(new IdleState(machine));
        }


    }
    @Override
    public void refund() {
        machine.resetTransaction();
        machine.setState(new IdleState(machine));
    }
    @Override
    public void restock(String productId, int quantity) {}
}