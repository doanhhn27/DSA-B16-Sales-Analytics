package gui;

import javax.swing.*;
import java.awt.*;

public class SalesChart extends JPanel {

    private long[] sales;
    private int from;
    private int to;

    public SalesChart(long[] sales) {
        setSales(sales);
        setBackground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    public void setSales(long[] sales) {
        if (sales == null || sales.length == 0) {
            throw new IllegalArgumentException("Chart data must contain at least one day.");
        }
        this.sales = sales;
        from = 0;
        to = 0;
        repaint();
    }

    public void setRange(int from, int to) {
        this.from = from;
        this.to = to;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (sales == null || sales.length == 0) {
            return;
        }

        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int left = 46;
            int right = getWidth() - 18;
            int top = 34;
            int bottom = getHeight() - 42;
            int plotWidth = right - left;
            int plotHeight = bottom - top;
            if (plotWidth <= 0 || plotHeight <= 0) {
                return;
            }

            double minValue = 0;
            double maxValue = 0;
            for (long value : sales) {
                minValue = Math.min(minValue, value);
                maxValue = Math.max(maxValue, value);
            }
            if (minValue == 0 && maxValue == 0) {
                maxValue = 1;
            }
            double valueRange = maxValue - minValue;
            int zeroY = top + (int) Math.round(maxValue / valueRange * plotHeight);

            g.setColor(new Color(107, 114, 128));
            g.drawString("Daily sales (large datasets are grouped for display)", left, 20);
            g.drawLine(left, zeroY, right, zeroY);

            int barCount = Math.min(sales.length, Math.max(1, plotWidth / 3));
            double slotWidth = (double) plotWidth / barCount;
            FontMetrics metrics = g.getFontMetrics();

            for (int bar = 0; bar < barCount; bar++) {
                int start = (int) ((long) bar * sales.length / barCount);
                int end = (int) ((long) (bar + 1) * sales.length / barCount);
                double total = 0;
                for (int day = start; day < end; day++) {
                    total += sales[day];
                }
                double average = total / (end - start);

                int valueY = top + (int) Math.round(
                        (maxValue - average) / valueRange * plotHeight);
                int barTop = Math.min(zeroY, valueY);
                int barHeight = Math.max(1, Math.abs(zeroY - valueY));
                int slotLeft = left + (int) Math.round(bar * slotWidth);
                int slotRight = left + (int) Math.round((bar + 1) * slotWidth);
                int barWidth = Math.max(1, (int) ((slotRight - slotLeft) * 0.7));
                int x = slotLeft + (slotRight - slotLeft - barWidth) / 2;

                boolean selected = from > 0 && from <= end && to >= start + 1;
                g.setColor(selected
                        ? new Color(251, 191, 36)
                        : new Color(70, 130, 180));
                g.fillRect(x, barTop, barWidth, barHeight);

                if (barCount <= 12) {
                    String valueLabel = Long.toString(Math.round(average));
                    int labelX = x + (barWidth - metrics.stringWidth(valueLabel)) / 2;
                    int labelY = average >= 0
                            ? Math.max(top + metrics.getAscent(), barTop - 5)
                            : Math.min(bottom, barTop + barHeight + metrics.getAscent());
                    g.setColor(new Color(107, 114, 128));
                    g.drawString(valueLabel, labelX, labelY);
                    String dayLabel = "Day " + (start + 1);
                    int dayX = slotLeft + (slotRight - slotLeft
                            - metrics.stringWidth(dayLabel)) / 2;
                    g.drawString(dayLabel, dayX, getHeight() - 12);
                }
            }

            if (barCount > 12) {
                for (int tick = 0; tick <= 5; tick++) {
                    int day = 1 + (int) ((long) tick * (sales.length - 1) / 5);
                    int x = left + (int) Math.round(plotWidth * tick / 5.0);
                    String label = "Day " + day;
                    g.setColor(new Color(107, 114, 128));
                    g.drawString(label, x - metrics.stringWidth(label) / 2, getHeight() - 12);
                }
            }
        } finally {
            g.dispose();
        }
    }
}
