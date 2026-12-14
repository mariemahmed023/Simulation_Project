package InventorySimulation;

import java.util.ArrayList;
import java.util.List;

public class CarDealershipInventoryManager {
    public static final int MAX_INVENTORY_CAPACITY = 10;
    public static final int MAX_SHOWROOM_CAPACITY = 5;
    public static final int CAR_SELLING_PROFIT = 10000;
    public static final int CAR_HOLDING_COST = 1000;

    private int inventory;
    private int showroom;
    private int totalShortage;
    private int totalSoldCars;
    private int totalDemand;
    private final List<DailySalesRecord> history = new ArrayList<>();

    public CarDealershipInventoryManager(int initialInventory, int initialShowroom) {
        setInventory(initialInventory);
        setShowroom(initialShowroom);
    }

    public void setInventory(int value) {
        if (value < 0 || value > MAX_INVENTORY_CAPACITY) {
            throw new IllegalArgumentException("Inventory must be between 0 and " + MAX_INVENTORY_CAPACITY);
        }
        this.inventory = value;
    }

    public void setShowroom(int value) {
        if (value < 0 || value > MAX_SHOWROOM_CAPACITY) {
            throw new IllegalArgumentException("Showroom must be between 0 and " + MAX_SHOWROOM_CAPACITY);
        }
        this.showroom = value;
    }

    // Processes a single day using a deterministic random variate u
    public DailySalesRecord processDayWithRandom(int day, DemandGenerator generator, double u) {
        int demand = generator.generateDemandFromRandom(u);
        return processDayWithDemand(day, u, demand);
    }

    // Processes a single day with an explicit demand value
    public DailySalesRecord processDayWithDemand(int day, double u, int demand) {
        if (demand < 0) {
            throw new IllegalArgumentException("Demand cannot be negative.");
        }

        int begInv = this.inventory;
        int begShow = this.showroom;

        // Sell from Inventory first up to its available stock
        int soldFromInv = Math.min(this.inventory, demand);
        this.inventory -= soldFromInv;

        int remainingDemand = demand - soldFromInv;

        // Sell remaining demand from Showroom after Inventory is depleted
        int soldFromShow = Math.min(this.showroom, remainingDemand);
        this.showroom -= soldFromShow;

        int totalSoldToday = soldFromInv + soldFromShow;
        int shortageToday = demand - totalSoldToday;
        int totalProfitToday = (totalSoldToday * CAR_SELLING_PROFIT);
        int holdingCostToday = (getInventory() + getShowroom()) * CAR_HOLDING_COST;
        int totalNetProfitToday = totalProfitToday - holdingCostToday;


        this.totalDemand += demand;
        this.totalSoldCars += totalSoldToday;
        this.totalShortage += shortageToday;

        DailySalesRecord record = new DailySalesRecord(
                day,
                u,
                demand,
                begInv,
                begShow,
                soldFromInv,
                soldFromShow,
                totalSoldToday,
                totalProfitToday,
                holdingCostToday,
                totalNetProfitToday,
                shortageToday,
                this.inventory,
                this.showroom
        );
        history.add(record);
        return record;
    }

    // Processes a single day using a newly generated random variate
    public DailySalesRecord processDay(int day, DemandGenerator generator) {
        double u = generator.nextUniform();
        return processDayWithRandom(day, generator, u);
    }

    public int getInventory() { return inventory; }
    public int getShowroom() { return showroom; }
    public int getTotalShortage() { return totalShortage; }
    public int getTotalSoldCars() { return totalSoldCars; }
    public int getTotalDemand() { return totalDemand; }
    public List<DailySalesRecord> getHistory() { return history; }
}
