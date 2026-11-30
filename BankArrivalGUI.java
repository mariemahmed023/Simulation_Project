
package BankSimulation;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class BankArrivalGUI extends Application {

    private TableView<Customer> customerTable;
    private Label totalLabel;
    private Label driveInLabel;
    private Label insideLabel;
    private Label serviceLabel;
    private Label statusLabel;

    private ArrivalSimulation simulation;

    @Override
    public void start(Stage stage) {

        simulation = new ArrivalSimulation();

        Label title = new Label("Bank Arrival & Routing System");
        title.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Customer arrivals and queue distribution"
        );

        createTable();

        totalLabel = new Label("Total Customers: 0");
        driveInLabel = new Label("Drive-in: 0");
        insideLabel = new Label("Inside Bank: 0");
        serviceLabel = new Label("Customer Service: 0");
        statusLabel = new Label("Waiting for simulation...");

        Button generateButton = new Button("Generate Customers");

        generateButton.setOnAction(e -> generateCustomers());

        HBox statistics = new HBox(
                20,
                totalLabel,
                driveInLabel,
                insideLabel,
                serviceLabel
        );

        statistics.setAlignment(Pos.CENTER);
        statistics.setPadding(new Insets(15));

        VBox layout = new VBox(
                15,
                title,
                subtitle,
                statistics,
                generateButton,
                customerTable,
                statusLabel
        );

        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);

        Scene scene = new Scene(layout, 1300, 700);

        stage.setTitle("Bank Simulation");
        stage.setScene(scene);
        stage.show();
    }

    private void createTable() {

        customerTable = new TableView<>();

        TableColumn<Customer, String> idColumn =
                new TableColumn<>("Customer ID");

        idColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        String.valueOf(cell.getValue().getCustomerId())
                )
        );

        TableColumn<Customer, String> randomColumn =
                new TableColumn<>("Arrival Random Number");

        randomColumn.setCellValueFactory(cell -> {
            double value =
                    cell.getValue().getArrivalRandomNumber();

            return new ReadOnlyStringWrapper(
                    value < 0 ? "N/A" : String.format("%.4f", value)
            );
        });

        TableColumn<Customer, String> typeRandomColumn =
                new TableColumn<>("Type Random Number");

        typeRandomColumn.setCellValueFactory(cell -> {
            double value =
                    cell.getValue().getCustomerTypeRandomNumber();

            return new ReadOnlyStringWrapper(
                    value < 0 ? "N/A" : String.format("%.4f", value)
            );
        });

        TableColumn<Customer, String> interArrivalColumn =
                new TableColumn<>("Inter-arrival Time");

        interArrivalColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        String.valueOf(
                                cell.getValue().getInterArrivalTime()
                        )
                )
        );

        TableColumn<Customer, String> arrivalColumn =
                new TableColumn<>("Arrival Time");

        arrivalColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        String.valueOf(cell.getValue().getArrivalTime())
                )
        );

        TableColumn<Customer, String> typeColumn =
                new TableColumn<>("Customer Type");

        typeColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getCustomerType()
                )
        );

        TableColumn<Customer, String> queueColumn =
                new TableColumn<>("Assigned Queue");

        queueColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getAssignedQueue()
                )
        );

        customerTable.getColumns().add(idColumn);
        customerTable.getColumns().add(randomColumn);
        customerTable.getColumns().add(typeRandomColumn);
        customerTable.getColumns().add(interArrivalColumn);
        customerTable.getColumns().add(arrivalColumn);
        customerTable.getColumns().add(typeColumn);
        customerTable.getColumns().add(queueColumn);

        idColumn.setPrefWidth(100);
        randomColumn.setPrefWidth(190);
        typeRandomColumn.setPrefWidth(180);
        interArrivalColumn.setPrefWidth(160);
        arrivalColumn.setPrefWidth(140);
        typeColumn.setPrefWidth(190);
        queueColumn.setPrefWidth(220);

        customerTable.setColumnResizePolicy(
                TableView.UNCONSTRAINED_RESIZE_POLICY
        );

        customerTable.setPrefHeight(400);
    }

    private void generateCustomers() {

        simulation = new ArrivalSimulation();

        ObservableList<Customer> data =
                FXCollections.observableArrayList(
                        simulation.runSimulation(10)
                );

        customerTable.setItems(data);

        BankQueues queues = simulation.getBankQueues();

        totalLabel.setText("Total Customers: " + data.size());

        driveInLabel.setText(
                "Drive-in: " + queues.getDriveInWaitingCount()
        );

        insideLabel.setText(
                "Inside Bank: " + queues.getInsideBankWaitingCount()
        );

        serviceLabel.setText(
                "Customer Service: " +
                queues.getCustomerServiceWaitingCount()
        );

        if (queues.isDriveInFull()) {
            statusLabel.setText(
                    "Drive-in queue is full. New cash customers go inside."
            );
        }
        else {
            statusLabel.setText(
                    "Customers generated and assigned successfully."
            );
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
