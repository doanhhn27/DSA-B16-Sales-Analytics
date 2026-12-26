package gui;

import core.BruteForceArray;
import core.FenwickTree;
import core.PrefixSumArray;
import core.RangeSumAPI;
import core.SalesDataGenerator;
import core.SegmentTree;
import core.BenchMark;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

public class MainWindow extends JFrame {

    private AlgorithmOption activeAlgorithm = AlgorithmOption.BRUTE_FORCE;
    private long[] sales = SalesDataGenerator.demoSales();
    private RangeSumAPI rangeSum = activeAlgorithm.create(sales);
    private final SalesChart chart = new SalesChart(sales);
    private final JComboBox<AlgorithmOption> algorithmSelector =
            new JComboBox<>(AlgorithmOption.values());
    private final JComboBox<DatasetOption> datasetSelector =
            new JComboBox<>(DatasetOption.values());
    private final JTextField fromField = new JTextField("2", 7);
    private final JTextField toField = new JTextField("4", 7);
    private final JTextField dayField = new JTextField("3", 7);
    private final JTextField valueField = new JTextField("10", 10);
    private final JLabel resultLabel = new JLabel("Select a range or update a day.");
    private final JButton benchmarkButton = new JButton("Run all benchmarks (1,000 ops)");

    public MainWindow() {
        setTitle("Sales Analytics - Range Sum Structures");
        setSize(1050, 650);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel settingsRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        settingsRow.add(new JLabel("Algorithm"));
        settingsRow.add(algorithmSelector);
        settingsRow.add(new JLabel("Dataset"));
        settingsRow.add(datasetSelector);

        JButton totalButton = new JButton("Total");
        JPanel queryRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        queryRow.add(new JLabel("From day"));
        queryRow.add(fromField);
        queryRow.add(new JLabel("to day"));
        queryRow.add(toField);
        queryRow.add(totalButton);

        JButton updateButton = new JButton("Update");
        JPanel updateRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        updateRow.add(new JLabel("Set day"));
        updateRow.add(dayField);
        updateRow.add(new JLabel("to"));
        updateRow.add(valueField);
        updateRow.add(updateButton);

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.add(settingsRow);
        controls.add(queryRow);
        controls.add(updateRow);
        controls.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        resultLabel.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(resultLabel, BorderLayout.CENTER);
        footer.add(benchmarkButton, BorderLayout.EAST);

        add(controls, BorderLayout.NORTH);
        add(chart, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        algorithmSelector.addActionListener(e -> changeAlgorithm());
        datasetSelector.addActionListener(e -> changeDataset());
        totalButton.addActionListener(e -> showTotal());
        updateButton.addActionListener(e -> updateDay());
        benchmarkButton.addActionListener(e -> runBenchmark());
    }

    private void changeAlgorithm() {
        AlgorithmOption selected = (AlgorithmOption) algorithmSelector.getSelectedItem();
        if (selected == null || selected == activeAlgorithm) {
            return;
        }

        try {
            RangeSumAPI newStructure = selected.create(sales);
            rangeSum = newStructure;
            activeAlgorithm = selected;
            resultLabel.setText("Using " + selected + " with " + sales.length + " days.");
        } catch (ArithmeticException ex) {
            algorithmSelector.setSelectedItem(activeAlgorithm);
            resultLabel.setText("This dataset exceeds the numeric range supported by "
                    + selected + ".");
        }
    }

    private void changeDataset() {
        DatasetOption selected = (DatasetOption) datasetSelector.getSelectedItem();
        if (selected == null) {
            return;
        }

        long[] newSales = selected.size == 5
                ? SalesDataGenerator.demoSales()
                : SalesDataGenerator.generateSales(selected.size, 20261223L + selected.size);
        RangeSumAPI newStructure = activeAlgorithm.create(newSales);

        sales = newSales;
        rangeSum = newStructure;
        chart.setSales(sales);
        fromField.setText("1");
        toField.setText(Integer.toString(sales.length));
        dayField.setText("1");
        resultLabel.setText("Loaded " + selected + " using " + activeAlgorithm + ".");
    }

    private void showTotal() {
        try {
            int from = Integer.parseInt(fromField.getText().trim());
            int to = Integer.parseInt(toField.getText().trim());
            if (from < 1 || to > sales.length || from > to) {
                resultLabel.setText("Enter a range between day 1 and day " + sales.length + ".");
                return;
            }

            long sum = rangeSum.rangeSum(from - 1, to - 1);
            chart.setRange(from, to);
            resultLabel.setText("Total from day " + from + " to day " + to + " = " + sum
                    + "  |  " + activeAlgorithm + " work: "
                    + rangeSum.getLastOperationWork());
        } catch (NumberFormatException ex) {
            resultLabel.setText("Enter whole numbers for the range.");
        } catch (ArithmeticException ex) {
            resultLabel.setText("The range total exceeds the supported numeric range.");
        }
    }

    private void updateDay() {
        try {
            int day = Integer.parseInt(dayField.getText().trim());
            long value = Long.parseLong(valueField.getText().trim());
            if (day < 1 || day > sales.length) {
                resultLabel.setText("Enter a day between 1 and " + sales.length + ".");
                return;
            }

            rangeSum.update(day - 1, value);
            sales[day - 1] = value;
            chart.repaint();
            resultLabel.setText("Day " + day + " is now " + value
                    + "  |  " + activeAlgorithm + " work: "
                    + rangeSum.getLastOperationWork());
        } catch (NumberFormatException ex) {
            resultLabel.setText("Enter whole numbers for the day and sales value.");
        } catch (ArithmeticException ex) {
            resultLabel.setText("That update would exceed the supported numeric range.");
        }
    }

    private void runBenchmark() {
        benchmarkButton.setEnabled(false);
        resultLabel.setText("Running benchmark for all algorithms and workloads...");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return BenchMark.runBenchmark(1_000);
            }

            @Override
            protected void done() {
                benchmarkButton.setEnabled(true);
                try {
                    JTextArea output = new JTextArea(get(), 24, 100);
                    output.setEditable(false);
                    output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                    output.setCaretPosition(0);
                    JOptionPane.showMessageDialog(
                            MainWindow.this,
                            new JScrollPane(output),
                            "Benchmark CSV",
                            JOptionPane.INFORMATION_MESSAGE);
                    resultLabel.setText("Benchmark completed for all algorithms and workloads.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    resultLabel.setText("Benchmark was interrupted.");
                    JOptionPane.showMessageDialog(
                            MainWindow.this, ex.toString(), "Benchmark error",
                            JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String message = cause == null ? ex.toString() : cause.toString();
                    resultLabel.setText("Benchmark failed.");
                    JOptionPane.showMessageDialog(
                            MainWindow.this, message, "Benchmark error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException ex) {
            System.out.println("System style not available, using the default one.");
        }

        Font font = new Font("Segoe UI", Font.PLAIN, 15);
        UIManager.put("Label.font", font);
        UIManager.put("Button.font", font);
        UIManager.put("TextField.font", font);
        UIManager.put("ComboBox.font", font);

        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }

    private enum AlgorithmOption {
        BRUTE_FORCE("Brute Force") {
            @Override
            RangeSumAPI create(long[] values) {
                return new BruteForceArray(values);
            }
        },
        PREFIX_SUM("Prefix Sum") {
            @Override
            RangeSumAPI create(long[] values) {
                return new PrefixSumArray(values);
            }
        },
        FENWICK_TREE("Fenwick Tree") {
            @Override
            RangeSumAPI create(long[] values) {
                return new FenwickTree(values);
            }
        },
        SEGMENT_TREE("Segment Tree") {
            @Override
            RangeSumAPI create(long[] values) {
                return new SegmentTree(values);
            }
        };

        private final String label;

        AlgorithmOption(String label) {
            this.label = label;
        }

        abstract RangeSumAPI create(long[] values);

        @Override
        public String toString() {
            return label;
        }
    }

    private enum DatasetOption {
        DEMO("5 days", 5),
        THOUSAND("1,000 days", 1_000),
        TEN_THOUSAND("10,000 days", 10_000),
        HUNDRED_THOUSAND("100,000 days", 100_000);

        private final String label;
        private final int size;

        DatasetOption(String label, int size) {
            this.label = label;
            this.size = size;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
