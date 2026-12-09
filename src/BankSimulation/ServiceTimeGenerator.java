package BankSimulation;
import java.util.Random;

public class ServiceTimeGenerator {
    private final Random random;

    public ServiceTimeGenerator(){
        this.random = new Random();
    }

    public ServiceTimeGenerator(long seed){
       this.random = new Random(seed);
    }

    public double generateServiceTime(String serviceType){
       double meanServiceTime;

       if(serviceType == null){
           meanServiceTime = 3.0;
       }
       else if (serviceType.equalsIgnoreCase("Account Service")) {
           meanServiceTime = 6.0;
       }
       else if (serviceType.equalsIgnoreCase("Deposit/Withdraw")) {
           meanServiceTime = 2.5;
       }
       else {
           meanServiceTime = 3.0;
       }
       double u = random.nextDouble();
       while (u == 0.0){
           u = random.nextDouble();
       }
       return -meanServiceTime * Math.log(u);
    }
}
