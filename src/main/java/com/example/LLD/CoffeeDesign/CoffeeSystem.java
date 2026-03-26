package com.example.LLD.CoffeeDesign;

public class CoffeeSystem {
    public static void main(String[] args){
        Coffee myOrder = new SimpleCoffee();
        myOrder = new MilkDecorator(myOrder);
        myOrder = new MilkDecorator(myOrder);
        myOrder = new LimitedSugarDecorator(myOrder);
        myOrder = new LimitedSugarDecorator(myOrder);
        myOrder = new LimitedSugarDecorator(myOrder);
        myOrder = new LimitedSugarDecorator(myOrder);
        myOrder = new LimitedSugarDecorator(myOrder);

        System.out.println("Cost of coffee is " + myOrder.getCost() +
                " Ingredients are:" + myOrder.getDescription());
    }
}

interface Coffee{
    double getCost();
    String getDescription();
    int getIngredientCount(String ingredient);
}

class SimpleCoffee implements Coffee{
    @Override
    public double getCost(){
        return 10.0;
    }

    @Override
    public String getDescription(){
        return "Simple Coffee";
    }

    @Override
    public int getIngredientCount(String ingredient){
        return 0;
    }
}

abstract class Decorator implements Coffee{
    protected final Coffee coffee;


    public Decorator(Coffee coffee){
        this.coffee = coffee;
    }

//    public double getCost(){
//        return coffee.getCost();
//    }
//
//    public String getDescription(){
//        return coffee.getDescription();
//    }


}

class MilkDecorator extends Decorator{
    MilkDecorator(Coffee coffee){
        super(coffee);
    }

    @Override
    public double getCost(){
        return coffee.getCost() + 0.75;
    }

    @Override
    public String getDescription(){
        return coffee.getDescription() + ", Milk";
    }

    @Override
    public int getIngredientCount(String ingredient){
        int count = coffee.getIngredientCount(ingredient);
        return "Milk".equalsIgnoreCase(ingredient) ? count+1: count;
    }


}

class SugarDecorator extends Decorator{
    SugarDecorator(Coffee coffee){
        super(coffee);
    }

    @Override
    public double getCost(){
        return coffee.getCost() + 0.50;
    }

    @Override
    public String getDescription(){
        return coffee.getDescription() + ", Sugar";
    }

    @Override
    public int getIngredientCount(String ingredient){
        int count = coffee.getIngredientCount(ingredient);
        return "Sugar".equalsIgnoreCase(ingredient) ? count+1: count;
    }
}

class LimitedSugarDecorator extends Decorator{
    private static final int MAX_SUGAR = 3;
    private final boolean applied;
    LimitedSugarDecorator(Coffee coffee){
        super(coffee);
        this.applied = coffee.getIngredientCount("Sugar") < MAX_SUGAR;
    }

    @Override
    public double getCost(){
        return applied ? coffee.getCost() + 0.50 : coffee.getCost();
    }

    @Override
    public String getDescription(){
        return applied ?  coffee.getDescription() + ", Sugar" : coffee.getDescription();
    }

    @Override
    public int getIngredientCount(String ingredient){
        int count = coffee.getIngredientCount(ingredient);
         if("Sugar".equalsIgnoreCase(ingredient) && applied){
             return count+1;
         }

         return count;
    }
}

