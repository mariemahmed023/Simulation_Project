
package BankSimulation;

public class RoutingTest {

    public static void main(String[] args) {

        BankQueues queues = new BankQueues();

        Customer c1 = new Customer(1, 0, 0, "Account Service");
        queues.addCustomer(c1);

        check(c1.getAssignedQueue().equals("Customer Service Queue"),
                "Account Service routing");

        Customer c2 = new Customer(2, 1, 1, "Deposit/Withdraw");
        queues.addCustomer(c2);

        check(c2.getAssignedQueue().equals("Drive-in Teller Queue"),
                "First cash customer");

        Customer c3 = new Customer(3, 1, 2, "Deposit/Withdraw");
        queues.addCustomer(c3);

        check(c3.getAssignedQueue().equals("Drive-in Teller Queue"),
                "Second cash customer");

        Customer c4 = new Customer(4, 1, 3, "Deposit/Withdraw");
        queues.addCustomer(c4);

        check(c4.getAssignedQueue().equals("Inside Bank Teller Queue"),
                "Redirect when Drive-in is full");

        queues.startDriveInService();

        Customer c5 = new Customer(5, 1, 4, "Deposit/Withdraw");
        queues.addCustomer(c5);

        check(c5.getAssignedQueue().equals("Drive-in Teller Queue"),
                "Drive-in space becomes available");

        System.out.println("All tests finished.");
    }

    public static void check(boolean condition, String testName) {
        if (condition) {
            System.out.println(testName + " : PASSED");
        } else {
            System.out.println(testName + " : FAILED");
        }
    }
}
