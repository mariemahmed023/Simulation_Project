import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;

public class InventorySalesDashboard extends JFrame {
    private final JTextField daysField = new JTextField("10", 6);
    private final JTextField initInvField = new JTextField("8", 6);
    private final JTextField initShowField = new JTextField("4", 6);
    private final JTextField seedField = new JTextField("12345", 8);

    private final JLabel invValueLabel = new JLabel("0 / 10");
    private final JLabel showValueLabel = new JLabel("0 / 5");
    private final JLabel demandValueLabel = new JLabel("0");
    private final JLabel soldValueLabel = new JLabel("0");
    private final JLabel shortageValueLabel = new JLabel("0");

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

        JButton runButton = new JButton("Run Simulation");
        runButton.addActionListener(e -> runSimulation());
        controlPanel.add(runButton);

        add(controlPanel, BorderLayout.NORTH);

        // Summary KPI cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        cardsPanel.add(createCard("Ending Inventory", invValueLabel));
        cardsPanel.add(createCard("Ending Showroom", showValueLabel));
        cardsPanel.add(createCard("Total Demand", demandValueLabel));
        cardsPanel.add(createCard("Total Sold", soldValueLabel));
        cardsPanel.add(createCard("Total Shortage", shortageValueLabel));

        // Daily simulation log table
        String[] columns = {
                "Day", "Rand (U)", "Demand", "Beg Inv", "Beg Show",
                "Sold Inv", "Sold Show", "Total Sold", "Shortage", "End Inv", "End Show"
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

            if (days <= 0) {
                JOptionPane.showMessageDialog(this, "Days must be greater than 0.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Default demand distribution (update to match the problem specification)
            int[] demands = {0, 1, 2, 3, 4};
            double[] probs = {0.10, 0.25, 0.35, 0.20, 0.10};

            DemandGenerator generator = new DemandGenerator(demands, probs, seed);
            CarDealershipInventoryManager manager = new CarDealershipInventoryManager(initInv, initShow);

            tableModel.setRowCount(0);
            for (int d = 1; d <= days; d++) {
                DailySalesRecord rec = manager.processDay(d, generator);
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
                        rec.getEndingShowroom()
                });
            }

            invValueLabel.setText(manager.getInventory() + " / " + CarDealershipInventoryManager.MAX_INVENTORY_CAPACITY);
            showValueLabel.setText(manager.getShowroom() + " / " + CarDealershipInventoryManager.MAX_SHOWROOM_CAPACITY);
            demandValueLabel.setText(String.valueOf(manager.getTotalDemand()));
            soldValueLabel.setText(String.valueOf(manager.getTotalSoldCars()));
            shortageValueLabel.setText(String.valueOf(manager.getTotalShortage()));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Simulation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventorySalesDashboard().setVisible(true));
    }
                                    }
