package InventorySimulation;

import java.util.ArrayList;
import java.util.List;

import static InventorySimulation.CarDealershipInventoryManager.MAX_INVENTORY_CAPACITY;
import static InventorySimulation.CarDealershipInventoryManager.MAX_SHOWROOM_CAPACITY;

public class CarDealerSimulator {
    private final CarDealershipInventoryManager manager;
    private final DemandGenerator demandGenerator;
    private final OrderManager orderManager;
    private final List<Integer> profitPerDay = new ArrayList<>();
    private final List<Integer> arrivalsPerDay = new ArrayList<>();
    private final List<Order> ordersPerDay = new ArrayList<>();

    public CarDealerSimulator(CarDealershipInventoryManager m, DemandGenerator d, OrderManager o) {
        this.manager = m;
        this.demandGenerator = d;
        this.orderManager = o;

        orderManager.addInitialOrder(5, 2);
    }

    public int receiveShipment(int day) {
        int carsArriving = 0;
        List<Order> shipment = orderManager.ordersArrivingToday(day);
        for (int i = 0; i < shipment.size(); i++) {
            carsArriving += shipment.get(i).getQuantity();
        }

        int showroomSpace = MAX_SHOWROOM_CAPACITY - manager.getShowroom();
        int toShowroom = Math.min(showroomSpace, carsArriving);

        int inventorySpace = MAX_INVENTORY_CAPACITY - manager.getInventory();
        int toInventory = Math.min(inventorySpace, (carsArriving - toShowroom));

        manager.setShowroom(manager.getShowroom() + toShowroom);
        manager.setInventory(manager.getInventory() + toInventory);

        return carsArriving;

    }

    public void runDay(int day) {
        arrivalsPerDay.add(receiveShipment(day));
        DailySalesRecord record = manager.processDay(day, demandGenerator);
        int dayProfit = record.getTotalNetProfit();
        Order order = null;

        if (orderManager.isReviewDay(day)) {
            int totalStock = manager.getInventory() + manager.getShowroom();
            order = orderManager.placeOrder(day, totalStock);
            if (order != null) {
                dayProfit -= 20000;
            }
        }
        ordersPerDay.add(order);
        profitPerDay.add(dayProfit);
    }

    public void runSimulation(int NOdays) {
        for (int i = 1; i <= NOdays; i++) {
            runDay(i);
        }
    }

    public double getTotalNetProfit() {
        double totalProfit = 0;
        for (int i = 0; i < profitPerDay.size(); i++) {
            totalProfit += profitPerDay.get(i);
        }
        return totalProfit;
    }

    public double getAverageNetProfit() {
        double avarageTotalProfit = 0;
        if (!profitPerDay.isEmpty()) { avarageTotalProfit = getTotalNetProfit()/profitPerDay.size(); }
        return avarageTotalProfit;
    }

    public List<Integer> getProfitPerDay() {
        return new ArrayList<>(profitPerDay);
    }

    public List<Integer> getArrivalsPerDay() {
        return new ArrayList<> (arrivalsPerDay);
    }

    public List<Order> getOrdersPerDay() {
        return new ArrayList<> (ordersPerDay);
    }

    public double getAverageEndingInventory() {
        double totalEndidngInv = 0;
        List<DailySalesRecord> dailySalesRecords= manager.getHistory();
        if (dailySalesRecords.size() <= 0) {
            return 0;
        }
        else {
            for (int i = 0; i < dailySalesRecords.size(); i++) {
                totalEndidngInv += dailySalesRecords.get(i).getEndingInventory();
            }

            return totalEndidngInv / dailySalesRecords.size();
        }
    }

    public double getAverageEndingShowroom() {
        double totalEndidngSh = 0;
        List<DailySalesRecord> dailySalesRecords= manager.getHistory();
        if (dailySalesRecords.size() <= 0) {
            return 0;
        }
        else {
            for (int i = 0; i < dailySalesRecords.size(); i++) {
                totalEndidngSh += dailySalesRecords.get(i).getEndingShowroom();
            }

            return totalEndidngSh / dailySalesRecords.size();
        }
    }

    public int getShortageDays() {
        int totalShortageDays = 0;
        List<DailySalesRecord> dailySalesRecords= manager.getHistory();
        for (int i = 0; i < dailySalesRecords.size(); i++) {
            if (dailySalesRecords.get(i).getShortage() > 0) {
                totalShortageDays++;
            }
        }
        return totalShortageDays;
    }

}
