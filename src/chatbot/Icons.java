package chatbot;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class Icons {

    public static Icon search(int size, Color color) {
        return new Icon() {
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double s = size / 24.0;
                g2.translate(x, y);
                g2.scale(s, s);
                g2.draw(new Ellipse2D.Double(5, 5, 11, 11));
                g2.draw(new Line2D.Double(14.5, 14.5, 20, 20));
                g2.dispose();
            }
        };
    }

    public static Icon sidebar(int size, Color color) {
        return new Icon() {
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double s = size / 24.0;
                g2.translate(x, y);
                g2.scale(s, s);
                g2.draw(new RoundRectangle2D.Double(3, 4, 18, 16, 3, 3));
                g2.draw(new Line2D.Double(9, 4, 9, 20));
                g2.dispose();
            }
        };
    }

    public static Icon newChat(int size, Color color) {
        return new Icon() {
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double s = size / 24.0;
                g2.translate(x, y);
                g2.scale(s, s);
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g2.draw(new Line2D.Double(12, 8, 12, 16));
                g2.draw(new Line2D.Double(8, 12, 16, 12));
                g2.dispose();
            }
        };
    }

    public static Icon dots(int size, Color color) {
        return new Icon() {
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                double s = size / 24.0;
                g2.translate(x, y);
                g2.scale(s, s);
                double r = 2.0;
                g2.fill(new Ellipse2D.Double(5 - r, 12 - r, r * 2, r * 2));
                g2.fill(new Ellipse2D.Double(12 - r, 12 - r, r * 2, r * 2));
                g2.fill(new Ellipse2D.Double(19 - r, 12 - r, r * 2, r * 2));
                g2.dispose();
            }
        };
    }
}