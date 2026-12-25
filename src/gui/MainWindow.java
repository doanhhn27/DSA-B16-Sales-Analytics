package gui;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {

    // Sample sales from the topic sheet: day 1 = 5, day 2 = 2, ...
    // Temporary: will be replaced by Student A's data structures
    private final long[] sales = {5, 2, 7, 3, 4};
    // Bar chart of daily sales
    private final SalesChart chart = new SalesChart(sales);
    // Input boxes (the text is the starting value, the number is the width)
    private final JTextField fromField = new JTextField("2", 5);
    private final JTextField toField = new JTextField("4", 5);
    private final JTextField dayField = new JTextField("3", 5);
    private final JTextField valueField = new JTextField("10", 5);

    // Shows the answer or an error message
    private final JLabel resultLabel = new JLabel("Result: -");

    public MainWindow() {
        setTitle("Live Sales Analytics");
        setSize(800, 500);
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

        // Row 2: change the sales of one day
        JButton updateButton = new JButton("Update");
        JPanel updateRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        updateRow.add(new JLabel("Set day"));
        updateRow.add(dayField);
        updateRow.add(new JLabel("to"));
        updateRow.add(valueField);
        updateRow.add(updateButton);

        // Put the two rows on top of each other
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

        // Window layout: controls at the top, chart in the middle, result at the bottom
        add(controls, BorderLayout.NORTH);
        add(chart, BorderLayout.CENTER);
        add(resultLabel, BorderLayout.SOUTH);

        // Connect each button to the method it runs
        totalButton.addActionListener(e -> showTotal());
        updateButton.addActionListener(e -> updateDay());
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
            long sum = 0;
            for (int day = from; day <= to; day++) {
                sum += sales[day - 1];          // day 1 is stored at index 0
            }
            chart.setRange(from, to);       // highlight the days that were added
            resultLabel.setText("Total from day " + from + " to day " + to + " = " + sum);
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
            chart.repaint();        // draw the chart again with the new value
            resultLabel.setText("Day " + day + " is now " + value);
        } catch (NumberFormatException ex) {
            resultLabel.setText("Please enter whole numbers only");
        }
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