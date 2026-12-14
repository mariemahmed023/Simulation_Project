package InventorySimulation;

import java.util.ArrayList;
import java.util.List;

public class OrderManager {
    private final int N;
    private final LeadTimeGenerator leadTimeGenerator;
    private final List<Order> placedOrders = new ArrayList<>();
    private int ordersMade = 0;

    public OrderManager (int N, LeadTimeGenerator generator) {
        if (N <= 0) {
            throw new IllegalArgumentException("Reviewing period cannot be les than 1.");
        }
        this.N = N;
        this.leadTimeGenerator = generator;

    }

    public boolean isReviewDay(int day) { return (day % N) == 0; }

    public void addInitialOrder(int quantity, int arrivalDay) {
        int orderDay = 0;
        int leadTime = arrivalDay;

        Order order = new Order(quantity, orderDay, arrivalDay, leadTime);
        placedOrders.add(order);
    }

    public Order placeOrder(int orderDay, int currentStock) {
        Order order;
        int placedOrdersQuantity = 0;
        for (int i = 0; i < placedOrders.size(); i++) {
            placedOrdersQuantity += placedOrders.get(i).getQuantity();
        }

        int quantity = 15 - (currentStock + placedOrdersQuantity);
        if (quantity <= 0) return null;
        else {
            int leadTime = leadTimeGenerator.nextLeadTime();
            int arrivalDay = orderDay + leadTime;
            order = new Order(quantity, orderDay, arrivalDay, leadTime);
            placedOrders.add(order);
            ordersMade++;
        }
        return order;
    }

    public List<Order> getPlacedOrders() {
        return placedOrders;
    }

    public ArrayList<Order> ordersArrivingToday(int day) {
        ArrayList<Order> arrivingOrders = new ArrayList<Order>();
        for (int i = 0; i < placedOrders.size(); i++) {
            if (placedOrders.get(i).getArrivalDay() == day) {
                arrivingOrders.add(placedOrders.get(i));
            }
        }
        placedOrders.removeAll(arrivingOrders);
        return arrivingOrders;
    }



}
