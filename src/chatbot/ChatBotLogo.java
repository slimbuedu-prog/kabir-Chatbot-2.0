package chatbot;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class ChatBotLogo extends JComponent {
    private final Color blue = new Color(15, 86, 145);

    public ChatBotLogo(int size) {
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        double w = getWidth();
        double h = getHeight();
        double scale = Math.min(w, h) / 100.0;
        g2.scale(scale, scale);

        g2.setColor(blue);

        // Antennas
        g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(24, 14, 24, 27));
        g2.draw(new Line2D.Double(76, 14, 76, 27));
        g2.fill(new Ellipse2D.Double(20, 7, 8, 8));
        g2.fill(new Ellipse2D.Double(72, 7, 8, 8));

        // Side ears
        g2.fill(new RoundRectangle2D.Double(10, 36, 12, 26, 8, 8));
        g2.fill(new RoundRectangle2D.Double(78, 36, 12, 26, 8, 8));

        // Head speech bubble
        g2.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new RoundRectangle2D.Double(22, 23, 56, 50, 30, 30));

        // Bubble tails
        Path2D topTail = new Path2D.Double();
        topTail.moveTo(50, 21);
        topTail.lineTo(62, 12);
        topTail.lineTo(58, 24);
        topTail.closePath();
        g2.fill(topTail);

        Path2D bottomTail = new Path2D.Double();
        bottomTail.moveTo(42, 73);
        bottomTail.lineTo(36, 87);
        bottomTail.lineTo(52, 75);
        bottomTail.closePath();
        g2.fill(bottomTail);

        // Happy eyes
        g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(35, 40, 11, 10, 20, 140, Arc2D.OPEN));
        g2.draw(new Arc2D.Double(54, 40, 11, 10, 20, 140, Arc2D.OPEN));

        // Smile
        g2.draw(new Arc2D.Double(43, 52, 14, 10, 200, 140, Arc2D.OPEN));

        g2.dispose();
    }
}