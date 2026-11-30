
package BankSimulation;

import java.util.Random;

public class ArrivalGenerator {

    private Random random;
    private double lastRandomNumber;

    public ArrivalGenerator() {
        random = new Random();
    }

    public double generateInterArrivalTime() {

        lastRandomNumber = random.nextDouble();

        if (lastRandomNumber < 0.15) {
            return 0;
        }
        else if (lastRandomNumber < 0.40) {
            return 1;
        }
        else if (lastRandomNumber < 0.65) {
            return 2;
        }
        else {
            return 3;
        }
    }

    public double getLastRandomNumber() {
        return lastRandomNumber;
    }
}
