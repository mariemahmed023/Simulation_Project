package InventorySimulation;

public class Order {
    private final int quantity;
    private final int orderDay;
    private final int arrivalDay;
    private final int leadTime;

    public Order(int q, int OD, int AD, int LT) {
        this.quantity = q;
        this.orderDay = OD;
        this.arrivalDay = AD;
        this.leadTime = LT;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getOrderDay() { return orderDay; }

    public int getArrivalDay() {
        return arrivalDay;
    }

    public int getLeadTime() { return leadTime; }

}
