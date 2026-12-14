package gui;

import InventorySimulation.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;

public class InventorySalesDashboard extends JFrame {
    private final JTextField daysField = new JTextField("10", 6);
    private final JTextField initInvField = new JTextField("3", 6);
    private final JTextField initShowField = new JTextField("4", 6);
    private final JTextField seedField = new JTextField("12345", 8);
    private final JTextField reviewField = new JTextField("3", 4);

    private final JLabel invValueLabel = new JLabel("0 / 10");
    private final JLabel showValueLabel = new JLabel("0 / 5");
    private final JLabel demandValueLabel = new JLabel("0");
    private final JLabel soldValueLabel = new JLabel("0");
    private final JLabel shortageValueLabel = new JLabel("0");
    private final JLabel avgSellingValueLabel = new JLabel("0");
    private final JLabel avgHoldingValueLabel = new JLabel("0");
    private final JLabel avgOrderingValueLabel = new JLabel("0");
    private final JLabel avgNetProfitValueLabel = new JLabel("0");
    private final JLabel avgEndInvValueLabel = new JLabel("0");
    private final JLabel avgEndShowValueLabel = new JLabel("0");
    private final JLabel shortageDaysValueLabel = new JLabel("0");
    private final JLabel expDemandValueLabel = new JLabel("0");
    private final JLabel expLeadTimeValueLabel = new JLabel("0");


    private final DefaultTableModel tableModel;

    public InventorySalesDashboard() {
        super("Car Dealer - Inventory & Sales Dashboard (Person 3)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top control panel for simulation parameters
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlPanel.add(new JLabel("Days:"));
        controlPanel.add(daysField);
        controlPanel.add(new JLabel("Init Inventory (0-10):"));
        controlPanel.add(initInvField);
        controlPanel.add(new JLabel("Init Showroom (0-5):"));
        controlPanel.add(initShowField);
        controlPanel.add(new JLabel("Seed:"));
        controlPanel.add(seedField);
        controlPanel.add(new JLabel("N:"));
        controlPanel.add(reviewField);

        JButton runButton = new JButton("Run Simulation");
        runButton.addActionListener(e -> runSimulation());
        controlPanel.add(runButton);

        add(controlPanel, BorderLayout.NORTH);

        // Summary KPI cards
        JPanel cardsPanel = new JPanel(new GridLayout(2, 7, 10, 10));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        cardsPanel.add(createCard("Ending Inventory", invValueLabel));
        cardsPanel.add(createCard("Ending Showroom", showValueLabel));
        cardsPanel.add(createCard("Total Demand", demandValueLabel));
        cardsPanel.add(createCard("Total Sold", soldValueLabel));
        cardsPanel.add(createCard("Total Shortage", shortageValueLabel));
        cardsPanel.add(createCard("Avg Net Profit / Day", avgNetProfitValueLabel));
        cardsPanel.add(createCard("Avg Ending Inventory", avgEndInvValueLabel));
        cardsPanel.add(createCard("Avg Ending Showroom", avgEndShowValueLabel));
        cardsPanel.add(createCard("Shortage Days", shortageDaysValueLabel));
        cardsPanel.add(createCard("Avg Selling Profit", avgSellingValueLabel));
        cardsPanel.add(createCard("Avg Holding Cost", avgHoldingValueLabel));
        cardsPanel.add(createCard("Avg Ordering Cost", avgOrderingValueLabel));
        cardsPanel.add(createCard("Avg Demand (exp / theo 1.36)", expDemandValueLabel));
        cardsPanel.add(createCard("Avg Lead Time (exp / theo 1.85)", expLeadTimeValueLabel));

        // Daily simulation log table
        String[] columns = {
                "Day", "Rand (U)", "Demand", "Beg Inv", "Beg Show",
                "Sold Inv", "Sold Show", "Total Sold", "Shortage", "End Inv", "End Show", "Arrived", "Order Qty", "Lead Time", "Selling Profit", "Holding Cost", "Ordering Cost", "Net Profit"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(table);

        JPanel centerContainer = new JPanel(new BorderLayout(10, 10));
        centerContainer.add(cardsPanel, BorderLayout.NORTH);
        centerContainer.add(tableScrollPane, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);

        runSimulation();
    }

    private JPanel createCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(titleLbl.getFont().deriveFont(Font.BOLD, 12f));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 18f));
        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void runSimulation() {
        try {
            int days = Integer.parseInt(daysField.getText().trim());
            int initInv = Integer.parseInt(initInvField.getText().trim());
            int initShow = Integer.parseInt(initShowField.getText().trim());
            long seed = Long.parseLong(seedField.getText().trim());
            int reviewPeriod = Integer.parseInt(reviewField.getText().trim());

            if (days <= 0) {
                JOptionPane.showMessageDialog(this, "Days must be greater than 0.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int[] demands = {0, 1, 2, 3};
            double[] demandProbs = {0.20, 0.34, 0.36, 0.10};
            int[] leadTimes = {1, 2, 3};
            double[] leadProbs = {0.40, 0.35, 0.25};

            DemandGenerator demandGen = new DemandGenerator(demands, demandProbs, seed);
            LeadTimeGenerator leadGen = new LeadTimeGenerator(leadTimes, leadProbs, seed + 1);
            CarDealershipInventoryManager manager = new CarDealershipInventoryManager(initInv, initShow);
            OrderManager orderManager = new OrderManager(reviewPeriod, leadGen);
            CarDealerSimulator sim = new CarDealerSimulator(manager, demandGen, orderManager);
            sim.runSimulation(days);

            List<DailySalesRecord> records = manager.getHistory();
            List<Integer> arrivals = sim.getArrivalsPerDay();
            List<Order> orders = sim.getOrdersPerDay();
            List<Integer> profits = sim.getProfitPerDay();


            tableModel.setRowCount(0);
            long totalSelling = 0;
            long totalHolding = 0;
            long totalOrdering = 0;
            long totalLeadTime = 0;
            int leadTimeCount = 0;
            for (int i = 0; i < records.size(); i++) {
                DailySalesRecord rec = records.get(i);
                Order order = orders.get(i);
                if (order != null) {
                    totalLeadTime += order.getLeadTime();
                    leadTimeCount++;
                }
                int selling = rec.getTotalProfit() ;
                int holding = rec.getHoldingCost();
                int ordering = (order == null) ? 0 : 20000;
                totalSelling += selling;
                totalHolding += holding;
                totalOrdering += ordering;
                tableModel.addRow(new Object[]{
                        rec.getDay(),
                        String.format(Locale.US, "%.4f", rec.getRandomNumber()),
                        rec.getDemand(),
                        rec.getBeginningInventory(),
                        rec.getBeginningShowroom(),
                        rec.getSoldFromInventory(),
                        rec.getSoldFromShowroom(),
                        rec.getTotalSold(),
                        rec.getShortage(),
                        rec.getEndingInventory(),
                        rec.getEndingShowroom(),
                        arrivals.get(i),
                        order == null ? "-" : order.getQuantity(),
                        order == null ? "-" : order.getLeadTime(),
                        selling,
                        holding,
                        ordering,
                        profits.get(i)
                });
            }

            invValueLabel.setText(manager.getInventory() + " / " + CarDealershipInventoryManager.MAX_INVENTORY_CAPACITY);
            showValueLabel.setText(manager.getShowroom() + " / " + CarDealershipInventoryManager.MAX_SHOWROOM_CAPACITY);
            demandValueLabel.setText(String.valueOf(manager.getTotalDemand()));
            soldValueLabel.setText(String.valueOf(manager.getTotalSoldCars()));
            shortageValueLabel.setText(String.valueOf(manager.getTotalShortage()));

            avgNetProfitValueLabel.setText(String.format(Locale.US, "%.2f", sim.getAverageNetProfit()));
            avgEndInvValueLabel.setText(String.format(Locale.US, "%.2f", sim.getAverageEndingInventory()));
            avgEndShowValueLabel.setText(String.format(Locale.US, "%.2f", sim.getAverageEndingShowroom()));
            shortageDaysValueLabel.setText(String.valueOf(sim.getShortageDays()));
            int n = records.size();
            avgSellingValueLabel.setText(String.format(Locale.US, "%.2f", (double) totalSelling / n));
            avgHoldingValueLabel.setText(String.format(Locale.US, "%.2f", (double) totalHolding / n));
            avgOrderingValueLabel.setText(String.format(Locale.US, "%.2f", (double) totalOrdering / n));
            double expDemand = (double) manager.getTotalDemand() / records.size();
            double expLeadTime = (leadTimeCount == 0) ? 0 : (double) totalLeadTime / leadTimeCount;
            expDemandValueLabel.setText(String.format(Locale.US, "%.3f", expDemand));
            expLeadTimeValueLabel.setText(String.format(Locale.US, "%.3f", expLeadTime));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Simulation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventorySalesDashboard().setVisible(true));
    }
}