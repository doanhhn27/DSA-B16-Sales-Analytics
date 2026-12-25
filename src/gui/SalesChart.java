package gui;

import javax.swing.*;
import java.awt.*;

// Draws one bar for each day of sales
public class SalesChart extends JPanel {

    private final long[] sales;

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
    // Swing calls this whenever the chart needs to be drawn
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);        // clear the old drawing

        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int margin = 40;        // empty space around the bars
        int chartHeight = getHeight() - 2 * margin;
        int slotWidth = (getWidth() - 2 * margin) / sales.length;

        // Find the largest value so the tallest bar fits the chart
        long max = 1;
        for (long value : sales) {
            max = Math.max(max, value);
        }

        for (int i = 0; i < sales.length; i++) {
            int barHeight = (int) (sales[i] * chartHeight / max);
            int x = margin + i * slotWidth;
            int y = getHeight() - margin - barHeight;      // y = 0 is the TOP of the panel

            boolean selected = i + 1 >= from && i + 1 <= to;

            if (from == 0) {
                g.setColor(new Color(70, 130, 180));       // nothing selected yet: blue
            } else if (selected) {
                g.setColor(new Color(251, 191, 36));       // inside the range: yellow
            } else {
                g.setColor(new Color(150, 170, 192));      // outside the range: grayish blue
            }

            g.fillRect(x + slotWidth / 4, y, slotWidth / 2, barHeight);

            g.setColor(new Color(107, 114, 128));
            g.drawString(String.valueOf(sales[i]), x + slotWidth / 2 - 4, y - 5);
            g.drawString("Day " + (i + 1), x + slotWidth / 2 - 15, getHeight() - margin + 18);
        }
    }
}