package com.example.LLD.QuickCommerce;

/*
 * Entities
 * 1. Product
 * 2. Cart
 * 3. Inventory
 * 4. Warehouse
 * 7. Order
 * 8. Item
 * 9.User
 * 10. DeliveryPartner
 * 11. Payment
 *
 *
 *
 * Core Requirements:
User can browse products
User can add/remove items to a Cart
User can place an Order
Order gets assigned to a DeliveryPartner
Multiple Warehouses — fulfill from nearest with stock
Order status tracking: PLACED → CONFIRMED → PICKED → OUT_FOR_DELIVERY → DELIVERED / CANCELLED
Inventory management per warehouse
Payment processing (simplified)
 * */

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class QuickCommerceApp {
    public static void main(String[] args){

    }
}

class Product{
    String name;
    Double price;
    String productId;

}

class User{
    String username;
    Cart cart;
    //..other details
}

class CartItem{
    Product product;
    Integer quantity;

    CartItem(Product product, Integer quantity){
        this.product = product;
        this.quantity = quantity;
    }

}

class OrderItem{
    String productId;
    String productName;
    Integer quantity;
    Double priceAtPurchase;

}

class Cart{
    List<CartItem> cartItemList = new ArrayList<>();

    public void addItem(CartItem cartItem){
        cartItemList.add(cartItem);
    }

    public  void removeItem(CartItem cartItem){
        //search for that item and remove
    }

    List<CartItem> getCartItemList(){
        return cartItemList;
    }

}

class Inventory_ {
    HashMap<String, Integer> stockMap = new HashMap<>();

}

class Warehouse{
    Inventory_ inventory;
}



class DeliveryPartner{
    String id;
    //...
}

enum OrderStatus{
    PLACED, CONFIRMED, CANCELLED, PICKED, OUT_FOR_DELIVERY, DELIVERED
}

class Payment {
    String paymentId;
    Double amount;
    PaymentStatus status;
    PaymentMethod paymentMethod; // UPI, CARD, COD
}

enum PaymentStatus {
    PENDING, SUCCESS, FAILED
}

enum PaymentMethod{
    CARD,
    UPI
}

class Order{
    User user;
    List<OrderItem> orderItems = new ArrayList<>();
    Warehouse warehouse;
    String orderId;
    DeliveryPartner deliveryPartner;
    OrderStatus status;
    Payment payment;
    Double amount;
}


// Services

class CartService{

    void addItemToCart(Cart cart,Product product, Integer quantity){
        cart.addItem(new CartItem(product, quantity));
    }

    void removeItemFromCart(Cart cart,CartItem item){
        cart.removeItem(item );
    }
}

class WarehouseService{
    List<Warehouse> warehouses = new ArrayList<>();

    Warehouse findNearestWarehouse(){
        return null;
    }

    void deductInventory(Warehouse warehouse, Order order){

    }


}

class PaymentService{
    Payment processPayment(Double amount, PaymentStrategy paymentStrategy){
        return paymentStrategy.pay(amount);
    }
}


class OrderService{
    WarehouseService warehouseService;
    PaymentService paymentService;
    List<OrderStatusObserver> observers = new ArrayList<>();

    void addObserver(OrderStatusObserver observer){
        observers.add(observer);
    }

    void updateStatus(Order order, OrderStatus status){
        order.status = status;
        for(OrderStatusObserver observer: observers){
            observer.onStatusChange(order, status);
        }
    }

    Order placeOrder(Cart cart, User user, PaymentStrategy method){
        //convert cartItem to orderItem
        Order order = new Order();
        order.user = user;
        order.orderItems = new ArrayList<>();
        double totalAmount = 0.0;
        for(CartItem cartItem : cart.getCartItemList()){
            OrderItem orderItem = new OrderItem();
            orderItem.productId = cartItem.product.productId;
            orderItem.quantity = cartItem.quantity;
            orderItem.priceAtPurchase = cartItem.product.price;

            totalAmount += orderItem.quantity*orderItem.priceAtPurchase;

            order.orderItems.add(orderItem);
        }
        order.amount = totalAmount;

        // find a warehouse
        Warehouse warehouse = warehouseService.findNearestWarehouse();

        if(warehouse == null){
            order.status = OrderStatus.CANCELLED;
            throw new RuntimeException("OutofStock");
        }
        order.warehouse = warehouse;

        // payment

        Payment payment = paymentService.processPayment(order.amount, method);

        if(payment == null) {
            order.status = OrderStatus.CANCELLED;
            throw new RuntimeException("PaymentFailed");
        }

        order.payment = payment;

        //deduct

        warehouseService.deductInventory(warehouse, order );

        order.status = OrderStatus.PLACED;

        return order;

    }
}


interface PaymentStrategy{
    Payment pay(double amount);
}

class CardPayment implements PaymentStrategy{
    public Payment pay(double amount){
        Payment payment = new Payment();
        payment.amount = amount;
        payment.paymentMethod = PaymentMethod.CARD;
        return payment;
    }
}

class UPIPayment implements PaymentStrategy{
    public Payment pay(double amount){
        Payment payment = new Payment();
        payment.amount = amount;
        payment.paymentMethod = PaymentMethod.UPI;
        return payment;
    }
}


interface OrderStatusObserver{
    void onStatusChange(Order order, OrderStatus orderStatus);
}

class UserNotificationObserver implements  OrderStatusObserver{

    @Override
    public void onStatusChange(Order order, OrderStatus orderStatus) {
        System.out.println("doing something");
    }
}

class DeliveryPartnerObserver implements OrderStatusObserver{
    @Override
    public void onStatusChange(Order order, OrderStatus orderStatus) {
        System.out.println("doing something");
    }
}