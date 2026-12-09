package BankSimulation;

public class BankServer {
    private final int serverId;
    private final String queueType;
    private boolean busy;
    private Customer currentCustomer;
    private double serviceEndTime;
    private double totalBusyTime;
    private int customerServed;

    public BankServer(int serverId, String queueType){
        this.serverId = serverId;
        this.queueType = queueType;
        this.busy = false;
        this.currentCustomer = null;
        this.serviceEndTime = Double.POSITIVE_INFINITY;
        this.totalBusyTime = 0.0;
        this.customerServed = 0;
    }

    public void startService(Customer customer, double currentTime, double serviceDuration){
        this.currentCustomer = customer;
        this.busy = true;
        this.serviceEndTime = currentTime + serviceDuration;
        this.totalBusyTime += serviceDuration;
        this.customerServed++;
    }

    public Customer finishService(){
        Customer finished = this.currentCustomer;
        this.currentCustomer = null;
        this.busy = false;
        this.serviceEndTime =  Double.POSITIVE_INFINITY;
        return finished;
    }

    public boolean isBusy() {
        return busy;
    }

    public int getServerId() {
        return serverId;
    }

    public String getQueueType() {
        return queueType;
    }

    public Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public double getServiceEndTime() {
        return serviceEndTime;
    }

    public double getTotalBusyTime() {
        return totalBusyTime;
    }

    public int getCustomerServed() {
        return customerServed;
    }

    public double getUtilization(double totalSimulationTime){
        if(totalSimulationTime <= 0) return 0.0;
        double util = (totalBusyTime / totalSimulationTime) * 100.0;
        return Math.min(util , 100.0);
    }
}
