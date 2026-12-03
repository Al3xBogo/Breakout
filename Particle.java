import java.awt.Color;
import java.awt.Graphics;


/**
 * Particle effect, when it spawns it just goes down with gravity
 * Key Concepts Used: classes/objects, variables, branching.
 */

public class Particle {
    /** Diameter of the particle in pixels. */
    public static final int SIZE = 5;
    /** Vertical acceleration in pixels per step per step (negative = up). */
    public static final double DDY = .2;
    /** Top-left x position of the particle. */
    private int x;
    /** Top-left y position of the particle. */
    public int y;
    /** Top-left x position as a double of the particle */
    private double xx;
    /** Horizontal velocity in pixels per step (negative = left). */
    private final double dx;
    /** Vertical velocity in pixels per step (negative = up). */
    private double dy;
    /** color */
    private final Color color;



    /**
     * Creates a particle at the given position with the given velocity.
     *
     * @param x  starting top-left x position
     * @param y  starting top-left y position
     * @param dx starting horizontal velocity
     * @param dy starting vertical velocity
     */
    public Particle(int x, int y, double dx, double dy, Color color) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.color = color;
        this.xx = x;
    }

    public void update() {
        xx = (xx + dx);
        y = (int) (y + dy);
        dy += DDY;
        x = (int) xx;
    }

    /**
     * Draws the particle.
     *
     * @param g the graphics context to draw on
     */
    public void draw(Graphics g) {
        g.setColor(color);
        g.fillOval(x, y, SIZE, SIZE);
    }
}
