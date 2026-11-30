
package BankSimulation;

import java.util.ArrayList;
import java.util.List;

public class ArrivalSimulation {

    private ArrivalGenerator arrivalGenerator;
    private CustomerTypeGenerator typeGenerator;
    private BankQueues bankQueues;

    public ArrivalSimulation() {
        arrivalGenerator = new ArrivalGenerator();
        typeGenerator = new CustomerTypeGenerator();
        bankQueues = new BankQueues();
    }

    public List<Customer> runSimulation(int numberOfCustomers) {

        List<Customer> customers = new ArrayList<>();
        double currentArrivalTime = 0;

        for (int i = 1; i <= numberOfCustomers; i++) {

            double interArrivalTime;
            double arrivalRandomNumber;

            if (i == 1) {
                interArrivalTime = 0;
                arrivalRandomNumber = -1;
            } else {
                interArrivalTime =
                        arrivalGenerator.generateInterArrivalTime();

                arrivalRandomNumber =
                        arrivalGenerator.getLastRandomNumber();

                currentArrivalTime += interArrivalTime;
            }

            String customerType =
                    typeGenerator.generateCustomerType();

            double customerTypeRandomNumber =
                    typeGenerator.getLastRandomNumber();

            Customer customer = new Customer(
                    i,
                    arrivalRandomNumber,
                    customerTypeRandomNumber,
                    interArrivalTime,
                    currentArrivalTime,
                    customerType
            );

            bankQueues.addCustomer(customer);
            customers.add(customer);
        }

        return customers;
    }

    public BankQueues getBankQueues() {
        return bankQueues;
    }
}
