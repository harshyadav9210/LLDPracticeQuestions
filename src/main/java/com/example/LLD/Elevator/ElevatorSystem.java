package com.example.LLD.Elevator;

/*
Entities
1. Elevator
3. ElevatorService(orchestrator)
4. enums-> ElevatorDirection, RequestType
5. Request

*/

import java.util.*;

public class ElevatorSystem {
    public static void main(String[] args) {
        ElevatorAssignmentStrategy strategy = new NearestElevatorAssignment();
        ElevatorService service = new ElevatorService(3, strategy);

        // External request: someone on floor 3 wants to go UP
        Request ext1 = new Request(RequestType.EXTERNAL, Direction.UP, -1, 3);
        service.handleExternalRequest(ext1);

        // External request: someone on floor 7 wants to go DOWN
        Request ext2 = new Request(RequestType.EXTERNAL, Direction.DOWN, -1, 7);
        service.handleExternalRequest(ext2);

        // Internal request: person inside elevator 0 wants to go to floor 5
        Request int1 = new Request(RequestType.INTERNAL, Direction.UP, 0, 5);
        service.handleInternalRequest(int1);

        // Internal request: person inside elevator 1 wants to go to floor 2
        Request int2 = new Request(RequestType.INTERNAL, Direction.DOWN, 1, 2);
        service.handleInternalRequest(int2);

        // Simulate 10 time steps
        System.out.println("=== Starting Simulation ===");
        for (int step = 1; step <= 10; step++) {
            System.out.println("--- Step " + step + " ---");
            service.moveElevators();
        }
        System.out.println("=== Simulation Complete ===");
    }
}


enum Direction {UP, DOWN, IDLE};
enum RequestType {INTERNAL, EXTERNAL};

class Request{
    int elevatorId; // -1 for external
    RequestType requestType;
    int floor;
    Direction direction;

    Request(RequestType requestType, Direction direction, int elevatorId, int floor){
        this.requestType = requestType;
        this.direction = direction;
        this.elevatorId = elevatorId;
        this.floor = floor;
    }

    void setElevatorId(int elevatorId){
        this.elevatorId = elevatorId;
    }



}

class Elevator{
    int elevatorId;
    int currentFloor;
    Direction direction;
    TreeSet<Integer> upStops = new TreeSet<>();
    TreeSet<Integer> downStops = new TreeSet<>(Collections.reverseOrder());

    Elevator(int id, int currentFloor){
        this.elevatorId = id;
        this.currentFloor = currentFloor;
        direction = Direction.IDLE;
    }
    void move(){
        if(direction == Direction.UP){
            moveUp();
        }else if(direction == Direction.DOWN){
            moveDown();
        }
    }

    void moveUp(){
        if(upStops.isEmpty()){
            switchDirection();
            return;
        }

        currentFloor++;
        if(upStops.remove(currentFloor)){
            System.out.println("Elevator " + elevatorId + " Stopped at " + currentFloor);
        }

        if(upStops.isEmpty()){
            switchDirection();
        }
    }

    void moveDown(){
        if(downStops.isEmpty()){
            switchDirection();
            return;
        }
        currentFloor--;
        if(downStops.remove(currentFloor)){
            System.out.println("Elevator " + elevatorId + " Stopped at " + currentFloor);
        }

        if(downStops.isEmpty()){
            switchDirection();
        }
    }

    private void switchDirection(){
        if(direction == Direction.UP){
            direction = downStops.isEmpty() ? Direction.IDLE : Direction.DOWN;
        }else if(direction == Direction.DOWN){
            direction = upStops.isEmpty() ? Direction.IDLE : Direction.UP;
        }
    }

    void addStop(Request request){
        if(request.floor > currentFloor){
            upStops.add(request.floor);
        }else{
            downStops.add(request.floor);
        }

        if(direction == Direction.IDLE){
            direction = (request.floor >= currentFloor ? Direction.UP : Direction.DOWN);
        }
    }


}

interface ElevatorAssignmentStrategy{
    Elevator findElevator(List<Elevator> elevatorList, Request request);
}

class NearestElevatorAssignment implements ElevatorAssignmentStrategy{

    private int getScore(Elevator e, int floor, Direction dir){
        if(e.currentFloor == floor) return 0;
        int distance = Math.abs(e.currentFloor- floor);

        if(e.direction == Direction.IDLE) return distance;

        boolean movingTowards = ((e.direction == Direction.UP && floor >= e.currentFloor && dir == Direction.UP) ||
                (e.direction == Direction.DOWN && floor <= e.currentFloor && dir == Direction.DOWN));

        if(movingTowards) return distance;

        // either return a penalty

        if(e.direction == Direction.UP && !e.upStops.isEmpty()){
            int lastStop = e.upStops.last();
            return (lastStop-e.currentFloor) + (lastStop-floor);
        }else if(e.direction == Direction.DOWN && !e.downStops.isEmpty()){
            int lastStop = e.downStops.last();
            return (e.currentFloor - lastStop) + (floor-lastStop);
        }

        return distance;


    }

    @Override
    public Elevator findElevator(List<Elevator> elevatorList, Request request){
        Elevator optimalElevator = null;
        int bestScore = Integer.MAX_VALUE;

        for(Elevator e : elevatorList){
            int score = getScore(e, request.floor, request.direction);
            if(score < bestScore){
                bestScore = score;
                optimalElevator = e;
            }
        }
        return optimalElevator;
    }
}


class ElevatorService{
    private List<Elevator> elevatorList;
    private ElevatorAssignmentStrategy elevatorAssignmentStrategy;

    ElevatorService(int numElevators, ElevatorAssignmentStrategy elevatorAssignmentStrategy){
        this.elevatorAssignmentStrategy = elevatorAssignmentStrategy;
        elevatorList = new ArrayList<>();
        for(int i=0; i<numElevators; i++){
            elevatorList.add(new Elevator(i,0));
        }
    }

    public void handleInternalRequest(Request request){
        Elevator elevator = elevatorList.get(request.elevatorId);
        elevator.addStop(request);
    }

    public void handleExternalRequest(Request request){
        Elevator elevator = elevatorAssignmentStrategy.findElevator(elevatorList, request);
        elevator.addStop(request);
    }


    public void moveElevators(){
        for(Elevator elevator: elevatorList){

            elevator.move();

        }
    }





}
