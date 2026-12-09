package statistics;

import BankSimulation.BankServiceSimulation;

public class BankServiceTest {
    public static void main(String[] args){
        System.out.println("Running Bank Service & Statistics Verification Tests...\n");

        BankServiceSimulation sim = new BankServiceSimulation(1 , 2 , 1 , 42L);
        sim.runSimulation(480.0 , 0.8);

        BankStatistics stats = sim.getStatistics();
        stats.printSummaryReport();

        assert  stats.getOverallCustomersServed() > 0 : "Error : No customers were served!";
        assert stats.getOverallAverageWaitTime() >= 0 : "Error : Wait time cannot be negative!";
        System.out.println("\n[SUCCESS] All service & statistics verification tests passed!");
    }
}
