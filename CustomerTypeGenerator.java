
package BankSimulation;

import java.util.Random;

public class CustomerTypeGenerator {

    private Random random;
    private double lastRandomNumber;

    public CustomerTypeGenerator() {
        random = new Random();
    }

    public String generateCustomerType() {

        lastRandomNumber = random.nextDouble();

        if (lastRandomNumber < 0.30) {
            return "Account Service";
        }
        else {
            return "Deposit/Withdraw";
        }
    }

    public double getLastRandomNumber() {
        return lastRandomNumber;
    }
}
