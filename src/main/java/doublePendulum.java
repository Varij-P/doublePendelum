import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.LinkedList;

public class doublePendulum extends JPanel implements Runnable {

    // Physics Constants & Variables
    private final double g = 9.81; // Gravity
    private final double L1 = 150.0; // Length of rod 1
    private final double L2 = 150.0; // Length of rod 2
    private final double m1 = 20.0;  // Mass 1
    private final double m2 = 20.0;  // Mass 2

    private double theta1 = Math.PI / 2; // Initial angle 1 (90 degrees)
    private double theta2 = Math.PI / 2; // Initial angle 2 (90 degrees)
    private double omega1 = 0.0; // Angular velocity 1
    private double omega2 = 0.0; // Angular velocity 2

    private final double dt = 0.1; // Time step for the Euler-Cromer integration

    // Center coordinates for the anchor point
    private final int cx = 400;
    private final int cy = 250;

    // Trail logic
    private final LinkedList<Point> trail = new LinkedList<>();
    private final int MAX_TRAIL = 150;

    public doublePendulum() {
        this.setPreferredSize(new Dimension(800, 800));
        this.setBackground(Color.DARK_GRAY);
    }

    // The heart of the simulation: Lagrangian Mechanics + Euler-Cromer Integration
    private void updatePhysics() {
        double delta = theta1 - theta2;

        // Denominator shared by both acceleration equations
        double den1 = 2 * m1 + m2 - m2 * Math.cos(2 * theta1 - 2 * theta2);

        // Calculate angular acceleration 1 (alpha1)
        double num1 = -g * (2 * m1 + m2) * Math.sin(theta1);
        double num2 = -m2 * g * Math.sin(theta1 - 2 * theta2);
        double num3 = -2 * Math.sin(delta) * m2 * (omega2 * omega2 * L2 + omega1 * omega1 * L1 * Math.cos(delta));
        double alpha1 = (num1 + num2 + num3) / (L1 * den1);

        // Calculate angular acceleration 2 (alpha2)
        double num4 = 2 * Math.sin(delta);
        double num5 = (omega1 * omega1 * L1 * (m1 + m2));
        double num6 = g * (m1 + m2) * Math.cos(theta1);
        double num7 = omega2 * omega2 * L2 * m2 * Math.cos(delta);
        double alpha2 = (num4 * (num5 + num6 + num7)) / (L2 * den1);

        // EULER-CROMER INTEGRATION:
        // Update velocities FIRST
        omega1 += alpha1 * dt;
        omega2 += alpha2 * dt;

        // Apply slight damping to prevent energy explosion over long periods
        omega1 *= 0.999;
        omega2 *= 0.999;

        // Update positions using the NEW velocities
        theta1 += omega1 * dt;
        theta2 += omega2 * dt;
    }

    @Override
    protected void paintComponent(Graphics g2) {
        super.paintComponent(g2);
        Graphics2D g = (Graphics2D) g2;

        // Turn on anti-aliasing for smooth lines
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Calculate (x, y) coordinates for Mass 1 and Mass 2
        int x1 = (int) (cx + L1 * Math.sin(theta1));
        int y1 = (int) (cy + L1 * Math.cos(theta1));

        int x2 = (int) (x1 + L2 * Math.sin(theta2));
        int y2 = (int) (y1 + L2 * Math.cos(theta2));

        // Manage trail
        trail.add(new Point(x2, y2));
        if (trail.size() > MAX_TRAIL) {
            trail.removeFirst();
        }

        // Draw the trail
        g.setColor(new Color(100, 200, 255, 150));
        g.setStroke(new BasicStroke(2));
        for (int i = 0; i < trail.size() - 1; i++) {
            Point p1 = trail.get(i);
            Point p2 = trail.get(i + 1);
            g.draw(new Line2D.Double(p1.x, p1.y, p2.x, p2.y));
        }

        // Draw rods
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3));
        g.draw(new Line2D.Double(cx, cy, x1, y1));
        g.draw(new Line2D.Double(x1, y1, x2, y2));

        // Draw masses
        int r1 = (int) m1;
        int r2 = (int) m2;

        g.setColor(Color.RED);
        g.fill(new Ellipse2D.Double(x1 - r1 / 2.0, y1 - r1 / 2.0, r1, r1));

        g.setColor(Color.BLUE);
        g.fill(new Ellipse2D.Double(x2 - r2 / 2.0, y2 - r2 / 2.0, r2, r2));

        // Draw anchor point
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(cx - 5, cy - 5, 10, 10));
    }

    // The game loop thread
    @Override
    public void run() {
        while (true) {
            updatePhysics();
            repaint(); // Triggers paintComponent

            try {
                Thread.sleep(16); // ~60 Frames Per Second
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Double Pendulum - Euler-Cromer");
        doublePendulum simulation = new doublePendulum();

        frame.add(simulation);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Start the simulation loop
        new Thread(simulation).start();
    }
}