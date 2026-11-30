package BankSimulation;

public class CustomerRouter {

    private final int DRIVE_IN_CAPACITY = 2;

    public String assignQueue(Customer customer,
                              int driveInWaitingCount) {

        if (customer.getCustomerType().equals("Account Service")) {

            return "Customer Service Queue";

        }
        else {

            if (driveInWaitingCount < DRIVE_IN_CAPACITY) {

                return "Drive-in Teller Queue";

            }
            else {

                return "Inside Bank Teller Queue";

            }
        }
    }
}

