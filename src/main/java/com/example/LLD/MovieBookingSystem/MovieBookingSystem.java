package com.example.LLD.MovieBookingSystem;

/*
Entities
1. Show
2. Screen
3. Theater
4. City
5. Seat
6. Ticket
7. User
8.Payment

Relationships
1. City -> multiple theaters
2. Theatre -> multiple screens
3. Screen -> Show & seats
5. Show -> List<ShowSeat>
6. Showseat -> seat + status
4. Ticket -> show, screen, seat, theater, user, payment
*/

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class MovieBookingSystem {
    public static void main(String[] args){}

}

class Seat{
    String id;
    int rowNumber;
    int number;
    SeatType seatType;

}

enum SeatStatus{ AVAILABLE, BOOKED, LOCKED}

enum SeatType {
    GOLD(200),
    SILVER(100),
    PLATINUM(300);

    private final int price;

    SeatType(int price){
        this.price = price;
    }

    public int getPrice(){
        return this.price;
    }



}

enum PaymentMethod{CARD, UPI, CASH}

class ShowSeat{
    Seat seat;
    SeatStatus status;
    Show show;
    String lockedByUserId;
    LocalDateTime lockedAt;

    ReentrantLock lock = new ReentrantLock();

    boolean lockSeat(String userId){
        lock.lock();
        try{
            if(status != SeatStatus.AVAILABLE) return false;
            status = SeatStatus.LOCKED;
            lockedByUserId = userId;
            lockedAt = LocalDateTime.now();
            return true;

        }finally {
            lock.unlock();
        }
    }

    boolean confirmBooking(String userId){
        lock.lock();
        try{
            if(status != SeatStatus.LOCKED || !lockedByUserId.equals(userId)) return false;
            status = SeatStatus.BOOKED;
            lockedByUserId = null;
            lockedAt = null;
            return true;
        }finally {
            lock.unlock();
        }
    }

    void cancelSeat() {
        lock.lock();
        try {
            status = SeatStatus.AVAILABLE;
            lockedByUserId = null;
            lockedAt = null;
        } finally {
            lock.unlock();
        }
    }

}

class Show{
    List<ShowSeat> showSeatList = new ArrayList<>();
    String id;
    String movieTitle;
    Screen screen;
    LocalDateTime startTime;
    LocalDateTime endTime;

    public ShowSeat getShowSeat(Seat seat){
        for(ShowSeat showSeat : showSeatList){
            if(showSeat.seat == seat){
                return showSeat;
            }
        }
        return null;
    }


}

class User{
    String userid;
}
class Payment{
    User user;
    LocalDateTime createdAt;
    PaymentMethod paymentMethod;
    double amount;
}
class Theatre{
    List<Screen> screens = new ArrayList<>();
}
class Screen{
    List<Show> shows = new ArrayList<>();
    List<Seat> seats = new ArrayList<>();

}

class Ticket{
    User user;
    Show show;
    Payment payment;
    List<ShowSeat> seats;
}

interface PaymentStrategy {
    Payment pay(User user, double amount);
}

class CardPayment implements PaymentStrategy{
    @Override
    public Payment pay(User user, double amount){
        Payment payment = new Payment();
        payment.amount = amount;
        payment.user = user;
        payment.createdAt = LocalDateTime.now();
        payment.paymentMethod = PaymentMethod.CARD;
        return payment;

    }
}

interface PricingStrategy{
    double calculatePrice(List<ShowSeat> seats);
}

class TierPricingStrategy implements PricingStrategy{

    @Override
    public double calculatePrice(List<ShowSeat> seats){
        double amount = 0;
        for(ShowSeat showSeat: seats){
            amount  += showSeat.seat.seatType.getPrice();
        }

        return amount;
    }
}


class BookingService{
    private final PricingStrategy pricingStrategy;

    BookingService(Theatre theatre, PricingStrategy pricingStrategy){
        this.pricingStrategy = pricingStrategy;
    }

    public Ticket bookTicket(User user, Show show, List<Seat> seats, PaymentStrategy paymentStrategy){
        List<ShowSeat> showSeatList = new ArrayList<>();

        for(Seat seat: seats){
            ShowSeat showSeat = show.getShowSeat(seat);
            if (showSeat == null) {
                rollback(showSeatList);
                throw new RuntimeException("Seat not found for this show");
            }

            if(showSeat.lockSeat(user.userid)){
                showSeatList.add(showSeat);
            }else{
                rollback(showSeatList);
                throw new RuntimeException("Choose diff seats");
            }

        }
        double amount = pricingStrategy.calculatePrice(showSeatList);
        Payment payment = paymentStrategy.pay(user, amount);

        if(payment == null){
            rollback(showSeatList);
            throw new RuntimeException("Payment failed");
        }

        for(ShowSeat showSeat: showSeatList){
            if(!showSeat.confirmBooking(user.userid)){
                rollback(showSeatList);
                throw new RuntimeException(("These tickets were booked"));
            }
        }

        Ticket ticket = new Ticket();
        ticket.user = user;
        ticket.seats = showSeatList;
        ticket.show = show;
        ticket.payment = payment;

        return ticket;
    }

    private void rollback(List<ShowSeat> showSeatList){
        for(ShowSeat showSeat: showSeatList){
            showSeat.cancelSeat();
        }
    }



}