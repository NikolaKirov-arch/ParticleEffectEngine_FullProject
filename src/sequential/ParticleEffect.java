package sequential;

import common.Config;
import common.Particle;
import common.ParticlePool;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class ParticleEffect extends JPanel {
    private final List<Particle> particles;
    private final ParticlePool   particlePool;
    private final boolean        continuousMode;
    private final boolean        enableGravity;
    private final double         gravity = 50.0;
    private final int            particleSize;
    private final double         velocityRange;
    private final int            W, H;          // window size
    private final int            emitX, emitY;  // emitter position
    private long lastFrameTime, frameStartTime;
    private int  frameCount;     private double fps;
    private final Timer timer;

    public ParticleEffect(Config cfg) {
        this.W = cfg.width();  this.H = cfg.height();
        this.emitX = cfg.emitterX();  this.emitY = cfg.emitterY();
        this.continuousMode = cfg.continuous();
        this.enableGravity  = cfg.gravity();
        this.particleSize   = 5;
        this.velocityRange  = 200;
        particles    = new CopyOnWriteArrayList<>();
        particlePool = new ParticlePool(cfg.count());
        setBackground(Color.BLACK);

        if (!continuousMode) createExplosion(cfg.count());

        /* 60 Hz Swing timer */
        timer = new Timer(16, e -> {
            long now = System.currentTimeMillis();
            if (lastFrameTime == 0) { lastFrameTime = now; frameStartTime = now; }
            double dt = (now - lastFrameTime) / 1000.0;
            lastFrameTime = now;

            updateParticles(dt);
            repaint();
            frameCount++;
            if (now - frameStartTime >= 1000) {
                fps = frameCount / ((now - frameStartTime) / 1000.0);
                frameCount = 0;
                frameStartTime = now;
            }
        });
        timer.start();
    }

    /* ---------- spawn helpers ---------- */
    private void createExplosion(int n) {
        Random r = new Random();
        for (int i=0;i<n;i++) {
            Particle p = particlePool.getParticle();
            if (p != null) {
                p.reset(emitX, emitY,
                        (r.nextDouble()-0.5)*velocityRange,
                        (r.nextDouble()-0.5)*velocityRange,
                        255,
                        new Color(r.nextInt(256),r.nextInt(256),r.nextInt(256)));
                particles.add(p);
            }
        }
    }
    private void emitContinuously() {
        Random r = new Random();
        for (int i=0;i<10;i++) {
            Particle p = particlePool.getParticle();
            if (p != null) {
                p.reset(emitX, emitY,
                        (r.nextDouble()-0.5)*velocityRange,
                        (r.nextDouble()-0.5)*velocityRange,
                        255,
                        new Color(r.nextInt(256),r.nextInt(256),r.nextInt(256)));
                particles.add(p);
            }
        }
    }

    /* ---------- main update ---------- */

    public void updateParticles(double dt) {
        for (Particle p : particles) {
            if (enableGravity) p.applyGravity(gravity, dt);
            p.update(dt);

            if (p.getX() <= 0 || p.getX() >= W) p.reverseVelocityX();
            if (p.getY() <= 0 || p.getY() >= H) p.reverseVelocityY();

            if (p.getTTL() <= 0) { particles.remove(p); particlePool.recycle(p); }
        }
        if (!continuousMode && particles.isEmpty()) createExplosion(1000);
        if (continuousMode) emitContinuously();
    }

    public java.util.List<Particle> getParticles() { return particles; }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (Particle p : particles) p.render(g, particleSize);
    }
}
