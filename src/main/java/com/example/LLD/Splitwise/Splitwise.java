package com.example.LLD.Splitwise;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
Entities
1. User
2. Expenses
4. BalanceSheet

Relationships
Group -> Users, Balancesheet, Expenses
Balancesheet -> Map<User, Map<User, amount>>
Expense -> paidBy, amount, Splittype, participant, split


*/

public class Splitwise {
    public static void main(String[] args) {
        // Create users
        User alice = new User();
        alice.username = "alice";
        alice.name = "Alice";
        alice.email = "alice@example.com";

        User bob = new User();
        bob.username = "bob";
        bob.name = "Bob";
        bob.email = "bob@example.com";

        User charlie = new User();
        charlie.username = "charlie";
        charlie.name = "Charlie";
        charlie.email = "charlie@example.com";

        SplitwiseService service = new SplitwiseService();
        List<User> participants = List.of(alice, bob, charlie);

        // Equal split: Alice pays $300, split among 3
        service.addExpense(alice, participants, 300, SplitType.EQUAL, List.of());
        System.out.println("=== After equal split (Alice pays $300) ===");
        service.showBalance(alice);
        service.showBalance(bob);
        service.showBalance(charlie);

        // Percent split: Bob pays $200, split 50%/30%/20%
        service.addExpense(bob, participants, 200, SplitType.PERCENT, List.of(50.0, 30.0, 20.0));
        System.out.println("\n=== After percent split (Bob pays $200) ===");
        service.showBalance(alice);
        service.showBalance(bob);
        service.showBalance(charlie);
    }
}
enum SplitType { EQUAL, EXACT, PERCENT}

class User{
    String username;
    String name;
    String email;
    Map<User, Double> balanceMap = new HashMap<>();

    @Override
    public String toString(){
        return username;
    }
}

class Split {
    User user;
    double amount;
}

class Expense{
    String id;
    User paidBy;
    double amount;
    SplitType splitType;
    List<Split> splits;
}

interface SplitStrategy{
    List<Split> calculateSplit(double amount, User paidBy, List<User> participants, List<Double> params);
}

class EqualSplitStrategy implements SplitStrategy{
    @Override
    public List<Split> calculateSplit(double amount, User paidBy, List<User> participants, List<Double> params){
        List<Split> splits = new ArrayList<>();
        double share  = amount/ participants.size();

        for(User user: participants){
            Split split = new Split();
            split.user = user;
            if(user == paidBy){
               continue;
            }else{
                split.amount = share;
            }

            splits.add(split);
        }

        return splits;
    }
}

class PercentSplitStrategy implements SplitStrategy{
    @Override
    public List<Split> calculateSplit(double amount, User paidBy, List<User> participants, List<Double> params){
        List<Split> splits = new ArrayList<>();

        if(participants.size() != params.size()){
            throw new RuntimeException("Invalid params");

        }

        for(int i=0; i<participants.size(); i++){
            if(participants.get(i) == paidBy) continue;;

            Split split = new Split();
            split.user = participants.get(i);
            split.amount = amount * params.get(i) / 100;
            splits.add(split);

        }

        return splits;

    }

}

class SplitwiseService{
    Map<User, List<Expense>> userExpenses = new HashMap<>();
    private static final Map<SplitType, SplitStrategy> strategyMap =Map.of(
            SplitType.EQUAL , new EqualSplitStrategy(),
            SplitType.PERCENT, new PercentSplitStrategy()

    );

    private SplitStrategy getStrategy(SplitType type){
        return strategyMap.get(type);

    }

    private void updateBalance(List<Split> splits, User paidBy){
        for(Split split: splits){

            User owed = split.user;
            double amount = split.amount;
            owed.balanceMap.merge(paidBy, -amount, Double::sum);
            paidBy.balanceMap.merge(owed, amount, Double::sum);

        }
    }


    void addExpense(User paidBy, List<User> participants, double amount, SplitType splitType, List<Double>params){
        Expense expense = new Expense();
        expense.paidBy = paidBy;
        expense.amount = amount;
        expense.splitType = splitType;
        expense.splits = getStrategy(splitType).calculateSplit(amount, paidBy, participants, params);

        userExpenses.computeIfAbsent(paidBy, k-> new ArrayList<>()).add(expense);

        updateBalance(expense.splits, paidBy);

    }

    void showBalance(User user ){
        if(user.balanceMap.isEmpty()){
            System.out.println(user.name + " has no balances ");
            return;
        }

        for(Map.Entry<User, Double> entry: user.balanceMap.entrySet()){
            double value = entry.getValue();

            if(value < 0){
                System.out.println( user + " Ows " + Math.abs(value) + " to " + entry.getKey());
            }else{
                System.out.println( entry.getKey() + " Ows " + value + " to " + user);
            }
        }
    }
}





