package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;

// Draws one bar for each day of sales
public class SalesChart extends JPanel {

    private long[] sales;

    private int from = 0;       // selected range, 0 means nothing selected
    private int to = 0;

    public SalesChart(long[] sales) {
        this.sales = sales;     // same array as MainWindow, not a copy
        setBackground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    // Remember which days to highlight, then draw the chart again
    public void setRange(int from, int to) {
        this.from = from;
        this.to = to;
        repaint();
    }

    // Show another set of sales, for example 100,000 days
    public void setSales(long[] sales) {
        this.sales = sales;
        repaint();
    }

    // Swing calls this whenever the chart needs to be drawn
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);        // clear the old drawing

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int margin = 40;        // empty space around the bars
        int chartHeight = getHeight() - 2 * margin;
        int chartWidth = Math.max(5, getWidth() - 2 * margin);

        // Every bar needs at least 5 pixels. With too many days, one bar shows a group of days
        int maxBars = chartWidth / 5;
        int group = (sales.length + maxBars - 1) / maxBars;         // days in one bar, rounded up
        int bars = (sales.length + group - 1) / group;
        double slotWidth = (double) chartWidth / bars;              // not rounded, so all gaps are equal

        // The value of a bar is the average of its days (group = 1: the value of that day)
        long[] values = new long[bars];
        long max = 1;
        for (int b = 0; b < bars; b++) {
            int first = b * group;
            int end = Math.min(first + group, sales.length);        // not included
            long sum = 0;
            for (int i = first; i < end; i++) {
                sum += sales[i];
            }
            values[b] = sum / (end - first);
            max = Math.max(max, values[b]);
        }

        // Decide how much text fits, so the labels never overlap
        FontMetrics fm = g2.getFontMetrics();
        int labelWidth = fm.stringWidth("Day " + sales.length) + 12;
        int step = (int) Math.ceil(labelWidth / slotWidth);         // 1 = every bar, 5 = every 5th bar
        boolean showValues = fm.stringWidth(String.valueOf(max)) + 2 <= slotWidth;

        for (int b = 0; b < bars; b++) {
            int firstDay = b * group + 1;
            int lastDay = Math.min(firstDay + group - 1, sales.length);
            double barHeight = (double) values[b] * chartHeight / max;
            double x = margin + b * slotWidth;
            double y = getHeight() - margin - barHeight;            // y = 0 is the TOP of the panel

            if (from == 0) {
                g2.setColor(new Color(70, 130, 180));       // nothing selected yet: blue
            } else if (firstDay <= to && lastDay >= from) {
                g2.setColor(new Color(251, 191, 36));       // inside the range: yellow
            } else {
                g2.setColor(new Color(150, 170, 192));      // outside the range: grayish blue
            }
            g2.fill(new Rectangle2D.Double(x + slotWidth / 4, y, slotWidth / 2, barHeight));

            g2.setColor(new Color(107, 114, 128));
            int center = (int) (x + slotWidth / 2);
            if (showValues) {
                String value = String.valueOf(values[b]);
                g2.drawString(value, center - fm.stringWidth(value) / 2, (int) y - 5);
            }
            // Always show the last day; the others only when there is enough space
            boolean lastBar = b == bars - 1;
            if (lastBar || (b % step == 0 && bars - 1 - b >= step)) {
                String day = "Day " + (lastBar ? lastDay : firstDay);
                g2.drawString(day, center - fm.stringWidth(day) / 2, getHeight() - margin + 18);
            }
        }

        if (group > 1) {
            String note = "Each bar = average of " + group + " days";
            g2.drawString(note, getWidth() - margin - fm.stringWidth(note), 20);
        }
    }
}