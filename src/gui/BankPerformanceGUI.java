package gui;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import BankSimulation.BankServiceSimulation;
import statistics.BankStatistics;

public class BankPerformanceGUI extends Application{
    private Spinner<Integer> driveInSpinner;
    private Spinner<Integer> insideSpinner;
    private Spinner<Integer> csSpinner;
    private TextField durationField;
    private TextField arrivalRateField;

    private Label totalServedLabel;
    private Label overallWaitLabel;
    private Label simTimeLabel;

    private TableView<QueueStatRow> statsTable;
    private BarChart<String, Number> waitTimeChart;
    private BarChart<String, Number> utilizationChart;

    @Override
    public void start(Stage primaryStage){
        primaryStage.setTitle("Bank Queue System - Service & Performance Dashboard");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f4f6f9");

        root.setTop(createControlPanel());
        root.setCenter(createResultPanel());

        Scene scene = new Scene(root, 1050, 680);
        primaryStage.setScene(scene);
        primaryStage.show();

        runAndDisplaySimulation();
    }

    private VBox createControlPanel(){
        Label title = new Label("Bank Service & Statistics Simulation");
        title.setFont(Font.font("System" , FontWeight.BOLD , 18));

        driveInSpinner = new Spinner<>(1, 5, 1);
        driveInSpinner.setPrefWidth(65);
        insideSpinner = new Spinner<>(1, 10 , 2);
        insideSpinner.setPrefWidth(65);
        csSpinner = new Spinner<>(1 ,5, 1);
        csSpinner.setPrefWidth(65);

        durationField = new TextField("480");
        durationField.setPrefWidth(65);
        arrivalRateField = new TextField("0.8");
        arrivalRateField.setPrefWidth(65);

        Button runBtn = new Button("Run Simulation");
        runBtn.setStyle("-fx-background-color: #2b579a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 15;");
        runBtn.setOnAction(e -> runAndDisplaySimulation());

        HBox controls = new HBox(12,
                new Label("Drive-In Tellers"), driveInSpinner,
                new Label("Inside Tellers:"),insideSpinner,
                new Label("Cs Agents:"),csSpinner,
                new Label("Duration (min):"),durationField,
                new Label("Arrival Rate (/min):"),arrivalRateField,
                runBtn
                );
        controls.setAlignment(Pos.CENTER_LEFT);

        totalServedLabel = new Label("Total Served: 0");
        overallWaitLabel = new Label("Overall Avg Wait: 0.00 min");
        simTimeLabel = new Label("Sim Duration: 0.00 min");
        String kpiStyle = "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1f3a60;";
        totalServedLabel.setStyle(kpiStyle);
        overallWaitLabel.setStyle(kpiStyle);
        simTimeLabel.setStyle(kpiStyle);

        HBox kpiBar = new HBox(30, totalServedLabel, overallWaitLabel, simTimeLabel);
        kpiBar.setPadding(new Insets(8, 12, 8, 12));
        kpiBar.setStyle("-fx-background-color: #e3ebf6; -fx-background-radius: 5;");

        VBox topBox = new VBox(10, title, controls, kpiBar);
        topBox.setPadding(new Insets(0, 0, 12, 0));
        return topBox;
    }

    private VBox createResultPanel(){
        statsTable = new TableView<>();
        statsTable.setPrefHeight(170);

        TableColumn<QueueStatRow, String> qCol = new TableColumn<>("Queue Type");
        qCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().queueName));
        qCol.setPrefWidth(210);

        TableColumn<QueueStatRow,String> servedCol = new TableColumn<>("Customers Served");
        servedCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().served));
        servedCol.setPrefWidth(140);

        TableColumn<QueueStatRow,String> avgWaitCol = new TableColumn<>("Avg Wait (min)");
        avgWaitCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().avgWait));
        avgWaitCol.setPrefWidth(130);

        TableColumn<QueueStatRow,String> maxWaitCol = new TableColumn<>("Max Wait (min)");
        maxWaitCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().maxWait));
        maxWaitCol.setPrefWidth(130);

        TableColumn<QueueStatRow,String> maxLenCol = new TableColumn<>("Max Queue Length");
        maxLenCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().maxLen));
        maxLenCol.setPrefWidth(150);

        TableColumn<QueueStatRow,String> utilCol = new TableColumn<>("Server Utilization");
        utilCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().utilization));
        utilCol.setPrefWidth(150);

        statsTable.getColumns().addAll(qCol, servedCol, avgWaitCol, maxWaitCol,  maxLenCol, utilCol);

        CategoryAxis xAxis1 = new CategoryAxis();
        NumberAxis yAxis1 = new NumberAxis();
        yAxis1.setLabel("Minutes");
        waitTimeChart = new BarChart<>(xAxis1, yAxis1);
        waitTimeChart.setTitle("Average Waiting Time per Queue");
        waitTimeChart.setLegendVisible(false);
        waitTimeChart.setAnimated(false);

        CategoryAxis xAxis2 = new CategoryAxis();
        NumberAxis yAxis2 = new NumberAxis(0, 100, 20);
        yAxis2.setLabel("Utilization (%)");
        utilizationChart = new BarChart<>(xAxis2, yAxis2);
        utilizationChart.setTitle("Server Utilization per Queue (%)");
        utilizationChart.setLegendVisible(false);
        utilizationChart.setAnimated(false);

        HBox chartsBox = new HBox(15 , waitTimeChart, utilizationChart);
        HBox.setHgrow(waitTimeChart, Priority.ALWAYS);
        HBox.setHgrow(utilizationChart, Priority.ALWAYS);

        return new VBox(15, statsTable, chartsBox);
    }

    private void runAndDisplaySimulation(){
        try {
         int dServers = driveInSpinner.getValue();
         int iServers = insideSpinner.getValue();
         int csServers = csSpinner.getValue();
         double duration = Double.parseDouble(durationField.getText().trim());
         double rate = Double.parseDouble(arrivalRateField.getText().trim());

         BankServiceSimulation sim = new BankServiceSimulation(dServers, iServers, csServers, 42L);
         sim.runSimulation(duration, rate);
         BankStatistics stats = sim.getStatistics();

         totalServedLabel.setText("Total Served: "+ stats.getOverallCustomersServed());
         overallWaitLabel.setText(String.format("Overall Avg Wait: %.2f min", stats.getOverallAverageWaitTime()));
         simTimeLabel.setText(String.format("Sim Duration : %.2f min" , stats.getTotalSimulationTime()));

            ObservableList<QueueStatRow> rows = FXCollections.observableArrayList();
            XYChart.Series<String, Number> waitSeries = new XYChart.Series<>();
            XYChart.Series<String, Number> utilSeries = new XYChart.Series<>();

            String[] queues = {"Drive-in Teller Queue" , "Inside Teller Queue" , "Customer Service Queue"};
            String[] shortNames = {"Drive-in" , "Inside Teller" , "Customer Service"};

            for (int i = 0 ; i < queues.length; i++){
                String q = queues[i];
                double avgW = stats.getAverageWaitTime(q);
                double util = stats.getAverageServerUtilization(q);

                rows.add(new QueueStatRow(
                        q,
                        String.valueOf(stats.getTotalCustomerServed(q)),
                        String.format("%.2f" , avgW),
                        String.format("%.2f" , stats.getMaxWaitTime(q)),
                        String.valueOf(stats.getMaxQueueLength(q)),
                        String.format("%.1f%%" , util)
                ));

                waitSeries.getData().add(new XYChart.Data<>(shortNames[i], avgW));
                utilSeries.getData().add(new XYChart.Data<>(shortNames[i], util));
            }

            statsTable.setItems(rows);
            waitTimeChart.getData().clear();
            waitTimeChart.getData().add(waitSeries);

            utilizationChart.getData().clear();
            utilizationChart.getData().add(utilSeries);
        }
        catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.ERROR, "Please enter valid numeric values for Duration and Arrival Rate.").showAndWait();
        }
    }

    public static class QueueStatRow{
        final String queueName, served , avgWait , maxWait, maxLen, utilization;
        public QueueStatRow(String q , String s, String aw, String mw, String ml, String u){
            this.queueName = q;
            this.served = s;
            this.avgWait = aw;
            this.maxWait = mw;
            this.maxLen = ml;
            this.utilization = u;
        }
    }

    public static void main(String[] args){
        launch(args);
    }
}
