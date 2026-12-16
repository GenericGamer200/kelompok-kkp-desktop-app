package Components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class RoundedPanel extends JPanel {

    private int cornerRadius = 20;
    private Color backgroundColor;
    private Color borderColor = null;
    private int borderThickness = 1;

    public RoundedPanel() {
        super();
        init();
    }

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        init();
    }

    public RoundedPanel(int radius) {
        super();
        this.cornerRadius = radius;
        init();
    }

    public RoundedPanel(LayoutManager layout, int radius, Color bgColor, Color borderColor) {
        super(layout);
        this.cornerRadius = radius;
        this.backgroundColor = bgColor;
        this.borderColor = borderColor;
        init();
    }

    private void init() {
        setOpaque(false);
    }

    public int getCornerRadius() {
        return cornerRadius;
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = Math.max(0, cornerRadius);
        repaint();
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }

    public Color getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int arc = cornerRadius;

        Color fill = (backgroundColor != null) ? backgroundColor : getBackground();
        if (fill != null) {
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, width - 1, height - 1, arc, arc);
        }

        if (borderColor != null && borderThickness > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderThickness));
            g2.drawRoundRect(0, 0, width - 1, height - 1, arc, arc);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}