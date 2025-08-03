package common;
import java.awt.*;

public class Particle implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private double x, y;
    private double vx, vy;
    private double ttl;
    private Color color;

public Particle() {
    this.x = 0;
    this.y = 0;
    this.vx = 0;
    this.vy = 0;
    this.ttl = 0;
    this.color = Color.WHITE;
}

public Particle(double x, double y, double vx, double vy, double ttl, Color color) {
    this.x = x;
    this.y = y;
    this.vx = vx;
    this.vy = vy;
    this.ttl = ttl;
    this.color = color;
}

public void reset(double x, double y, double vx, double vy, double ttl, Color color) {
    this.x = x;
    this.y = y;
    this.vx = vx;
    this.vy = vy;
    this.ttl = ttl;
    this.color = color;
}

public void update(double dt) {
        x  += vx * dt;
        y  += vy * dt;
        ttl--;
}

public java.awt.Color getColor() { return color; }


    public void applyGravity(double g, double dt) {
        vy += g * dt;   // sign chosen so particles fall down-screen
    }

public void render(Graphics g, int particleSize) {
    int alpha = (int) Math.max(0, ttl);
    g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
    g.fillOval((int) x, (int) y, particleSize, particleSize);
}

public double getTTL() {
    return ttl;
}

public double getX() {
    return x;
}

public double getY() {
    return y;
}

public void reverseVelocityX() {
    vx = -vx;
}

public void reverseVelocityY() {
    vy = -vy;
}
}