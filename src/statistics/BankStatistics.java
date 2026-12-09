package statistics;

import BankSimulation.BankServer;
import java.util.*;

public class BankStatistics {
    private final Map<String , List<Double>> waitTimeByQueue = new HashMap<>();
    private final Map<String , List<Double>> serviceTimeByQueue = new HashMap<>();
    private final Map<String , Integer> maxQueueLengths = new HashMap<>();
    private List<BankServer> servers = new ArrayList<>();
    private double totalSimulationTime = 0.0;

    public BankStatistics(){
        String[] queues = {"Drive-in Teller Queue" , "Inside Teller Queue" , "Customer Service Queue"};
        for (String q : queues){
            waitTimeByQueue.put(q , new ArrayList<>());
            serviceTimeByQueue.put(q , new ArrayList<>());
            maxQueueLengths.put(q , 0);
        }
    }

    public void recordCustomerService(String queueName , double waitTime, double serviceTime){
        waitTimeByQueue.computeIfAbsent(queueName, k -> new ArrayList<>()).add(waitTime);
        serviceTimeByQueue.computeIfAbsent(queueName , k -> new ArrayList<>()).add(serviceTime);
    }

    public void updateMaxQueueLength(String queueName , int currentLength){
        maxQueueLengths.put(queueName , Math.max(maxQueueLengths.getOrDefault(queueName , 0) , currentLength));
    }

    public void setTotalSimulationTime(double totalSimulationTime){
        this.totalSimulationTime = totalSimulationTime;
    }

    public void setServers(List<BankServer> servers){
        this.servers = servers;
    }

    public double getAverageWaitTime(String queueName){
        List<Double> waits = waitTimeByQueue.getOrDefault(queueName , Collections.emptyList());
        if(waits.isEmpty()) return  0.0;
        return waits.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
    }

    public double getMaxWaitTime(String queueName){
        List<Double> waits = waitTimeByQueue.getOrDefault(queueName , Collections.emptyList());
        return  waits.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
    }

    public double getAverageServiceTime(String queueName){
        List<Double> services = serviceTimeByQueue.getOrDefault(queueName , Collections.emptyList());
        if(services.isEmpty()) return 0.0;
        return services.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    public int getTotalCustomerServed(String queueName){
        return waitTimeByQueue.getOrDefault(queueName , Collections.emptyList()).size();
    }

    public int getMaxQueueLength(String queueName){
        return maxQueueLengths.getOrDefault(queueName , 0);
    }

    public double getAverageServerUtilization(String queueName){
        double sum = 0.0;
        int count = 0;
        for (BankServer s : servers){
            if(s.getQueueType().equals(queueName)){
                sum += s.getUtilization(totalSimulationTime);
                count++;
            }
        }
        return count == 0 ? 0.0 : sum / count;
    }

    public double getOverallAverageWaitTime(){
        double total = 0.0;
        int count = 0;
        for (List<Double> list : waitTimeByQueue.values()){
            for (double w : list){
                total += w;
                count++;
            }
        }
        return count == 0 ? 0.0 : total / count;
    }

    public int getOverallCustomersServed(){
        return waitTimeByQueue.values().stream().mapToInt(List::size).sum();
    }

    public List<BankServer> getServers(){
        return servers;
    }

    public double getTotalSimulationTime(){
        return totalSimulationTime;
    }

    public void printSummaryReport(){
        System.out.println("==============================================");
        System.out.println("      BANK QUEUE SIMULATION - PERFORMANCE REPORT      ");
        System.out.println("==============================================");
        System.out.printf("Total Simulation Time : %.2f mins%n", totalSimulationTime);
        System.out.printf("Total Customers Served: %d%n", getOverallCustomersServed());
        System.out.printf("Overall Avg Wait Time : %.2f mins%n", getOverallAverageWaitTime());
        System.out.println("----------------------------------------------");

        String[] queues = {"Drive-in Teller Queue" , "Inside Teller Queue" , "Customer Service Queue"};

        for (String q : queues){
            System.out.println("Queue: " + q);
            System.out.printf(" - Customers Served : %d%n",getTotalCustomerServed(q));
            System.out.printf(" - Avg Wait Time    : %.2f mins%n" , getAverageWaitTime(q));
            System.out.printf("  - Max Wait Time    : %.2f mins%n", getMaxWaitTime(q));
            System.out.printf("   - Avg Service Time  : %.2f mins%n" , getAverageServiceTime(q));
            System.out.printf("  - Max Queue Length  : %d%n", getMaxQueueLength(q));
            System.out.printf("   - Server Utilization : %.2f%%%n" , getAverageServerUtilization(q));
            System.out.println("----------------------------------------------");
        }
    }
}
