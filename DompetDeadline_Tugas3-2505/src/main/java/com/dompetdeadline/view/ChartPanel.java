
package com.dompetdeadline.view;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;

public class ChartPanel extends JPanel {

    private Map<String, Long> values = new LinkedHashMap<>();

    private final Color navy = new Color(32, 54, 83);
    private final Color teal = new Color(27, 133, 121);

    public ChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(400, 300));
    }

    private static Font labelFont(int style, int size) {
        Font f = new Font("Trebuchet MS", style, size);

        return f.getFamily().equalsIgnoreCase("Trebuchet MS")
            ? f
            : new Font("SansSerif", style, size);
    }

    public void setValues(Map<String, Long> data) {
        values = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int w = getWidth();
        int h = getHeight();

        int left = 78;
        int right = 18;
        int top = 22;
        int bottom = 48;

        int plotW = Math.max(1, w - left - right);
        int plotH = Math.max(1, h - top - bottom);

        g.setFont(labelFont(Font.PLAIN, 10));

        if (values.isEmpty()) {
            g.setColor(new Color(105, 120, 138));
            g.setFont(labelFont(Font.ITALIC, 12));

            g.drawString(
                "Belum ada pengeluaran pada bulan ini.",
                left,
                top + 35
            );

            g.dispose();
            return;
        }

        long max = 1;

        for (long v : values.values()) {
            max = Math.max(max, v);
        }

        int ticks = 4;

        for (int i = 0; i <= ticks; i++) {
            int y = top + plotH - (plotH * i / ticks);
            long val = max * i / ticks;

            g.setColor(new Color(232, 237, 242));
            g.drawLine(left, y, left + plotW, y);

            g.setColor(new Color(95, 108, 123));
            g.setFont(labelFont(Font.PLAIN, 10));

            String label = compact(val);

            g.drawString(
                label,
                Math.max(
                    2,
                    left - g.getFontMetrics().stringWidth(label) - 8
                ),
                y + 4
            );
        }

        List<Map.Entry<String, Long>> entries =
            new ArrayList<>(values.entrySet());

        int slot = Math.max(1, plotW / entries.size());
        int barW = Math.max(12, Math.min(48, slot / 2));

        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, Long> e = entries.get(i);

            int x = left + i * slot + (slot - barW) / 2;

            int bh = (int) Math.round(
                (double) e.getValue() / max * plotH
            );

            int y = top + plotH - bh;

            g.setColor(teal);
            g.fillRoundRect(
                x,
                y,
                barW,
                Math.max(2, bh),
                10,
                10
            );

            g.setColor(navy);
            g.setFont(labelFont(Font.BOLD, 11));

            String name = e.getKey();

            if (name.length() > 11) {
                name = name.substring(0, 10) + "…";
            }

            int sw = g.getFontMetrics().stringWidth(name);

            g.drawString(
                name,
                x + (barW - sw) / 2,
                top + plotH + 18
            );

            String amount = compact(e.getValue());

            g.setFont(labelFont(Font.BOLD, 10));

            g.drawString(
                amount,
                x + (
                    barW - g.getFontMetrics().stringWidth(amount)
                ) / 2,
                Math.max(top + 10, y - 5)
            );
        }

        g.dispose();
    }

    private String compact(long n) {
        if (n >= 1_000_000) {
            return String.format(
                Locale.ROOT,
                "%.1f jt",
                n / 1_000_000.0
            );
        }

        if (n >= 1_000) {
            return String.format(
                Locale.ROOT,
                "%.0f rb",
                n / 1_000.0
            );
        }

        return NumberFormat.getIntegerInstance(
            new Locale("id", "ID")
        ).format(n);
    }
}