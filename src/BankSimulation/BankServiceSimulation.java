package BankSimulation;

import statistics.BankStatistics;
import java.util.*;

public class BankServiceSimulation {
    private final List<BankServer> servers;
    private final ServiceTimeGenerator serviceGenerator;
    private final Random arrivalRandom;
    private final BankStatistics statistics;

    private final Queue<Customer> driveInQueue = new LinkedList<>();
    private final Queue<Customer> insideQueue = new LinkedList<>();
    private  final Queue<Customer> customerServiceQueue = new LinkedList<>();

    private final Map<Customer , String> customerServiceTypes = new HashMap<>();

    private double currentTime;
    private int nextCustomerId;

    public BankServiceSimulation(int driveInServers, int insideServers, int csServers, long seed){
        this.servers = new ArrayList<>();
        this.serviceGenerator = new ServiceTimeGenerator(seed);
        this.arrivalRandom = new Random(seed + 1);
        this.statistics = new BankStatistics();

        int id = 1;
        for (int i = 0 ; i < driveInServers; i++){
            servers.add(new BankServer(id++, "Drive-in Teller Queue"));
        }
        for (int i = 0; i < insideServers; i++){
            servers.add(new BankServer(id++, "Inside Teller Queue"));
        }
        for (int i = 0 ; i < csServers ; i++){
            servers.add(new BankServer(id++ , "Customer Service Queue"));
        }
    }

    public void runSimulation(double simulationDurationMinutes, double arrivalRatePerMinute){
        currentTime = 0.0;
        nextCustomerId = 1;
        double nextArrivalTime = generateInterArrivalTime(arrivalRatePerMinute);

        while (currentTime < simulationDurationMinutes || hasActiveCustomers()){
            BankServer nextFinishingServer = getNextFinishingServer();
            double nextServiceCompletionTime = (nextFinishingServer != null)
                    ? nextFinishingServer.getServiceEndTime()
                    : Double.POSITIVE_INFINITY;
            if(nextArrivalTime <= nextServiceCompletionTime && nextArrivalTime <= simulationDurationMinutes ){
                currentTime = nextArrivalTime;
                handleArrival();
                nextArrivalTime = currentTime + generateInterArrivalTime(arrivalRatePerMinute);
            }
            else if (nextFinishingServer != null && nextServiceCompletionTime < Double.POSITIVE_INFINITY) {
                currentTime = nextServiceCompletionTime;
                handleDeparture(nextFinishingServer);
            }
            else {
                break;
            }
        }
        statistics.setTotalSimulationTime(currentTime);
        statistics.setServers(servers);
    }

    private void handleArrival(){
        String serviceType = arrivalRandom.nextDouble() < 0.25 ? "Account Service" : "Deposit/Withdraw";
        int isDriveIn = (!serviceType.equals("Account Service") && arrivalRandom.nextDouble() < 0.4) ? 1 : 0;

        Customer customer = new Customer(nextCustomerId++ , currentTime , isDriveIn, serviceType);
        String targetQueue = determineQueue(customer , serviceType , isDriveIn);

        BankServer freeServer = findAvailableServer(targetQueue);
        if(freeServer != null){
            double serviceTime = serviceGenerator.generateServiceTime(serviceType);
            freeServer.startService(customer , currentTime , serviceTime);
            statistics.recordCustomerService(targetQueue , 0.0 , serviceTime);
        }
        else {
            enqueueCustomer(customer , targetQueue);
        }
    }

    private void handleDeparture(BankServer server){
        Customer finished = server.finishService();

        if(finished != null){
            customerServiceTypes.remove(finished);
        }
        String qType = server.getQueueType();
        Queue<Customer> queue = getQueueByName(qType);

        if(!queue.isEmpty()){
            Customer nextCustomer = queue.poll();
            double waitTime = currentTime - nextCustomer.getArrivalTime();
            String sType = customerServiceTypes.getOrDefault(nextCustomer , "Deposit/Withdraw");
            double serviceTime = serviceGenerator.generateServiceTime(sType);
            server.startService(nextCustomer , currentTime , serviceTime);
            statistics.recordCustomerService(qType , waitTime , serviceTime);
        }
    }

    private String determineQueue(Customer customer, String serviceType , int isDriveIn){
        String q = customer.getAssignedQueue();
        if(q != null && !q.isEmpty()) {
           String lower = q.toLowerCase();
           if(lower.contains("drive")) return "Drive-in Teller Queue";
           if(lower.contains("customer") || lower.contains("service") || lower.contains("account")) return "Customer Service Queue";
           if (lower.contains("inside")) return "Inside Teller Queue";
        }
        if("Account Service".equalsIgnoreCase(serviceType)){
            return "Customer Service Queue";
        }
        return (isDriveIn == 1) ? "Drive-in Teller Queue" : "Inside Teller Queue";
    }

    private void enqueueCustomer(Customer customer, String queueName){
        Queue<Customer> q = getQueueByName(queueName);
        q.add(customer);
        statistics.updateMaxQueueLength(queueName, q.size());
    }

    private Queue<Customer> getQueueByName(String queueName){
        if("Drive-in Teller Queue".equals(queueName)) return driveInQueue;
        if ("Customer Service Queue".equals(queueName)) return customerServiceQueue;
        return insideQueue;
    }

    private BankServer findAvailableServer(String queueType){
        for (BankServer server : servers){
            if(!server.isBusy() && server.getQueueType().equals(queueType)){
                return server;
            }
        }
        return null;
    }

    private BankServer getNextFinishingServer(){
        BankServer earliest = null;
        double minTime = Double.POSITIVE_INFINITY;
        for(BankServer server : servers){
            if(server.isBusy() && server.getServiceEndTime() < minTime){
                minTime = server.getServiceEndTime();
                earliest = server;
            }
        }
        return earliest;
    }

    private boolean hasActiveCustomers(){
        if(!driveInQueue.isEmpty() || !insideQueue.isEmpty() || !customerServiceQueue.isEmpty()){
            return true;
        }
        for (BankServer s : servers){
            if(s.isBusy()) return true;
        }
        return false;
    }
    private double generateInterArrivalTime(double rate){
        double u = arrivalRandom.nextDouble();
        while (u == 0.0) u = arrivalRandom.nextDouble();
        return -Math.log(u) / rate;
    }

    public BankStatistics getStatistics(){
        return statistics;
    }
}

