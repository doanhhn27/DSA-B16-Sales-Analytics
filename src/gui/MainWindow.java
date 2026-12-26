package gui;

import javax.swing.*;
import java.awt.*;

import core.BruteForceArray;
import core.FenwickTree;
import core.RangeSumAPI;
import core.SegmentTree;
import core.BenchMark;
import core.PrefixSumArray;
import core.SalesDataGenerator;

public class MainWindow extends JFrame {

    // Sample sales from the topic sheet: day 1 = 5, day 2 = 2, ...
    // This array is used to draw the chart; "structure" below answers the queries
    private long[] sales = SalesDataGenerator.demoSales();
    // Bar chart of daily sales
    private final SalesChart chart = new SalesChart(sales);

    // Dropdown to choose the method, and the data structure in use right now
    private final JComboBox<String> methodBox = new JComboBox<>(new String[]{"Brute force", "Prefix sum", "Fenwick tree", "Segment tree"});
    private RangeSumAPI structure = new BruteForceArray(sales);


    // Dropdown to choose how many days of data to use; both lists are in the same order
    private final int[] dataSizes = {5, 1_000, 10_000, 100_000};
    private final JComboBox<String> dataBox = new JComboBox<>(new String[]{"5 days", "1,000 days", "10,000 days", "100,000 days"});

    private final JButton benchmarkButton = new JButton("Run benchmark");    

    // Input boxes (the text is the starting value, the number is the width)
    private final JTextField fromField = new JTextField("2", 5);
    private final JTextField toField = new JTextField("4", 5);
    private final JTextField dayField = new JTextField("3", 5);
    private final JTextField valueField = new JTextField("10", 5);

    // Shows the answer or an error message
    private final JLabel resultLabel = new JLabel("Result: -");

    public MainWindow() {
        setTitle("Live Sales Analytics");
        setSize(1250, 650);
        setLocationRelativeTo(null);            // open in the middle of the screen
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Row 1: ask for the total of a range of days
        JButton totalButton = new JButton("Total");
        JPanel queryRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        queryRow.add(new JLabel("From day"));
        queryRow.add(fromField);
        queryRow.add(new JLabel("to day"));
        queryRow.add(toField);
        queryRow.add(totalButton);
        queryRow.add(Box.createHorizontalStrut(15));   // empty space, 15 pixels wide
        queryRow.add(new JLabel("Method"));
        methodBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        queryRow.add(methodBox);
        queryRow.add(Box.createHorizontalStrut(15));
        queryRow.add(new JLabel("Data"));
        dataBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        queryRow.add(dataBox);

        // Row 2: change the sales of one day
        JButton updateButton = new JButton("Update");
        JPanel updateRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        updateRow.add(new JLabel("Set day"));
        updateRow.add(dayField);
        updateRow.add(new JLabel("to"));
        updateRow.add(valueField);
        updateRow.add(updateButton);

        // Put the two groups side by side
        JPanel controls = new JPanel(new BorderLayout());
        controls.add(queryRow, BorderLayout.WEST);
        controls.add(updateRow, BorderLayout.EAST);

        // Looks: white background, some space around, larger result text
        queryRow.setOpaque(false);
        updateRow.setOpaque(false);
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        resultLabel.setBorder(BorderFactory.createEmptyBorder(12, 22, 16, 22));
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        resultLabel.setOpaque(true);        // needed to show a background color
        resultLabel.setBackground(Color.WHITE);

        // Bottom row: result on the left, benchmark button on the right
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 22));
        footer.add(resultLabel, BorderLayout.CENTER);
        footer.add(benchmarkButton, BorderLayout.EAST);

        // Window layout: controls at the top, chart in the middle, result at the bottom
        add(controls, BorderLayout.NORTH);
        add(chart, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        // Connect each button to the method it runs
        totalButton.addActionListener(e -> showTotal());
        updateButton.addActionListener(e -> updateDay());
        methodBox.addActionListener(e -> changeMethod());
        dataBox.addActionListener(e -> changeData());
        benchmarkButton.addActionListener(e -> runBenchmark());
    }

    // Runs when "Total" is clicked
    private void showTotal() {
        try {
            int from = Integer.parseInt(fromField.getText().trim());
            int to = Integer.parseInt(toField.getText().trim());
            if (from < 1 || to > sales.length || from > to) {
                resultLabel.setText("Please enter a range between 1 and " + sales.length);
                return;
            }
            long start = System.nanoTime();
            long sum = structure.rangeSum(from - 1, to - 1);   // day 1 is stored at index 0
            long time = System.nanoTime() - start;
            chart.setRange(from, to);       // highlight the days that were added
            resultLabel.setText("Total from day " + from + " to day " + to + " = " + sum
                + "   |   " + methodBox.getSelectedItem() + ": "
                + structure.getLastOperationWork() + " steps, " + time + " ns");
        } catch (NumberFormatException ex) {
            resultLabel.setText("Please enter whole numbers only");
        }
    }

    // Runs when "Update" is clicked
    private void updateDay() {
        try {
            int day = Integer.parseInt(dayField.getText().trim());
            long value = Long.parseLong(valueField.getText().trim());
            if (day < 1 || day > sales.length) {
                resultLabel.setText("Please enter a day between 1 and " + sales.length);
                return;
            }
            sales[day - 1] = value;
            structure.update(day - 1, value);       // keep the data structure in sync
            chart.repaint();        // draw the chart again with the new value
            showTotal();
        } catch (NumberFormatException ex) {
            resultLabel.setText("Please enter whole numbers only");
        }
    }

    // Runs when another method is chosen in the dropdown
    private void changeMethod() {
        String method = (String) methodBox.getSelectedItem();
        if (method.equals("Brute force")) {
            structure = new BruteForceArray(sales);
        } else if (method.equals("Prefix sum")) {
            structure = new PrefixSumArray(sales);
        } else if (method.equals("Fenwick tree")) {
            structure = new FenwickTree(sales);
        } else {
            structure = new SegmentTree(sales);
        }
        resultLabel.setText("Now using: " + method);
    }

    // Runs when another data size is chosen in the dropdown
    private void changeData() {
        int days = dataSizes[dataBox.getSelectedIndex()];
        if (days == 5) {
            sales = SalesDataGenerator.demoSales();
            fromField.setText("2");
            toField.setText("4");
        } else {
            sales = SalesDataGenerator.generateSales(days, 16);    // same seed = same data every time
            fromField.setText(String.valueOf(days / 5));           // for example 20000
            toField.setText(String.valueOf(days * 7 / 10));        // for example 70000
        }
        chart.setSales(sales);
        changeMethod();             // build the data structure again from the new data
        showTotal();
    }

    // Runs when "Run benchmark" is clicked
    private void runBenchmark() {
        benchmarkButton.setEnabled(false);
        resultLabel.setText("Running benchmark, please wait...");

        // SwingWorker does the slow work in the background, so the window does not freeze
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return BenchMark.runBenchmark(1_000);
            }

            @Override
            protected void done() {         // runs when the benchmark is finished
                benchmarkButton.setEnabled(true);
                try {
                    JTextArea output = new JTextArea(get(), 24, 100);
                    output.setEditable(false);
                    output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                    JOptionPane.showMessageDialog(MainWindow.this, new JScrollPane(output));
                    resultLabel.setText("Benchmark finished");
                } catch (Exception ex) {
                    resultLabel.setText("Benchmark failed: " + ex.getMessage());
                }
            }
        }.execute();
    }
    public static void main(String[] args) {
        // Use the Windows style for buttons and boxes instead of the old Java style
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            System.out.println("System style not available, using the default one");
        }

        // One larger font for the whole window
        Font font = new Font("Segoe UI", Font.PLAIN, 15);
        UIManager.put("Label.font", font);
        UIManager.put("Button.font", font);
        UIManager.put("TextField.font", font);

        // Swing windows should be created on Swing's own thread
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}