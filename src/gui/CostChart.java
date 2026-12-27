package gui;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;

// Compares the average cost of one operation for the 4 methods, on 100,000 days
public class CostChart extends JPanel {

    private final String[] workloads = {"query-heavy", "balanced", "update-heavy"};
    private final String[] workloadNames = {"Read-heavy (90% queries)", "Balanced (50 / 50)", "Update-heavy (90% updates)"};
    private final String[] methods = {"BruteForceArray", "PrefixSumArray", "FenwickTree", "SegmentTree"};
    private final String[] methodNames = {"Brute force", "Prefix sum", "Fenwick tree", "Segment tree"};
    private final Color[] colors = {new Color(42, 120, 214), new Color(235, 104, 52), new Color(27, 175, 122), new Color(237, 161, 0)};

    // cost[w][m] = average time in ns of one operation, for workload w and method m
    private final double[][] cost = new double[3][4];

    public CostChart(String csv) {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(900, 440));
        readResults(csv);
    }

    // Each line looks like: size,workload,structure,operation,count,avg_ns,p95_ns,avg_work
    private void readResults(String csv) {
        double[][] totalTime = new double[3][4];
        double[][] operations = new double[3][4];
        for (String line : csv.split("\\R")) {      // \\R means "end of line"
            String[] part = line.split(",");
            if (!part[0].equals("100000")) {
                continue;                           // skip the header and the smaller sizes
            }
            for (int w = 0; w < 3; w++) {
                for (int m = 0; m < 4; m++) {
                    if (part[1].equals(workloads[w]) && part[2].equals(methods[m])) {
                        double count = Double.parseDouble(part[4]);
                        totalTime[w][m] += count * Double.parseDouble(part[5]);
                        operations[w][m] += count;
                    }
                }
            }
        }
        for (int w = 0; w < 3; w++) {
            for (int m = 0; m < 4; m++) {
                cost[w][m] = totalTime[w][m] / operations[w][m];    // queries and updates together
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 90;
        int top = 90;
        int bottom = getHeight() - 45;
        int chartHeight = bottom - top;
        Color text = new Color(75, 85, 99);

        g.setColor(text);
        g.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g.drawString("Average time per operation on 100,000 days (ns, lower is better)", 20, 28);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Legend: one colored square for each method
        for (int m = 0; m < 4; m++) {
            g.setColor(colors[m]);
            g.fillRect(20 + m * 130, 45, 12, 12);
            g.setColor(text);
            g.drawString(methodNames[m], 38 + m * 130, 56);
        }

        // Log scale: every line is 10 times larger than the line below it (10^1 to 10^6)
        for (int power = 1; power <= 6; power++) {
            int y = bottom - (power - 1) * chartHeight / 5;
            g.setColor(new Color(229, 231, 235));
            g.drawLine(left, y, getWidth() - 20, y);
            g.setColor(text);
            g.drawString(String.format(Locale.US, "%,d", (long) Math.pow(10, power)), 20, y + 5);
        }

        // One group of 4 bars for each workload
        int groupWidth = (getWidth() - left - 20) / 3;
        int barWidth = groupWidth / 6;
        for (int w = 0; w < 3; w++) {
            int groupX = left + w * groupWidth;
            for (int m = 0; m < 4; m++) {
                int height = (int) ((Math.log10(cost[w][m]) - 1) * chartHeight / 5);
                height = Math.max(height, 1);
                int x = groupX + (m + 1) * barWidth;
                g.setColor(colors[m]);
                g.fillRect(x, bottom - height, barWidth - 4, height);

                String label = String.format(Locale.US, "%,.0f", cost[w][m]);
                int labelWidth = g.getFontMetrics().stringWidth(label);
                g.setColor(text);
                g.drawString(label, x + (barWidth - 4 - labelWidth) / 2, bottom - height - 6);
            }
            int nameWidth = g.getFontMetrics().stringWidth(workloadNames[w]);
            g.drawString(workloadNames[w], groupX + (groupWidth - nameWidth) / 2, bottom + 24);
        }
    }
}