package BankSimulation;

import java.util.LinkedList;
import java.util.Queue;

public class BankQueues {

    private Queue<Customer> driveInQueue;
    private Queue<Customer> insideBankQueue;
    private Queue<Customer> customerServiceQueue;

    private static final int DRIVE_IN_CAPACITY = 2;

    public BankQueues() {

        driveInQueue = new LinkedList<>();
        insideBankQueue = new LinkedList<>();
        customerServiceQueue = new LinkedList<>();
    }

    public void addCustomer(Customer customer) {

        if (customer.getCustomerType().equals("Account Service")) {

            customer.setAssignedQueue("Customer Service Queue");
            customerServiceQueue.add(customer);
        }
        else {

            if (driveInQueue.size() < DRIVE_IN_CAPACITY) {

                customer.setAssignedQueue("Drive-in Teller Queue");
                driveInQueue.add(customer);
            }
            else {

                customer.setAssignedQueue("Inside Bank Teller Queue");
                insideBankQueue.add(customer);
            }
        }
    }

    public Customer startDriveInService() {
        return driveInQueue.poll();
    }

    public Customer startInsideBankService() {
        return insideBankQueue.poll();
    }

    public Customer startCustomerService() {
        return customerServiceQueue.poll();
    }

    public int getDriveInWaitingCount() {
        return driveInQueue.size();
    }

    public int getInsideBankWaitingCount() {
        return insideBankQueue.size();
    }

    public int getCustomerServiceWaitingCount() {
        return customerServiceQueue.size();
    }

    public boolean isDriveInFull() {
        return driveInQueue.size() >= DRIVE_IN_CAPACITY;
    }
}
