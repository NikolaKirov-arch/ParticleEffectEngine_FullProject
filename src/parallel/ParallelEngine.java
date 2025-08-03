package parallel;

import common.*;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/** Multithreaded engine: physics per frame = parallel stream. */
public class ParallelEngine implements Engine {

    private final List<Particle> particles = new CopyOnWriteArrayList<>();
    private final ParticlePool   pool;
    private final boolean       continuous, gravityOn;
    private static final double GRAVITY = 50;
    private final Random rng = new Random();
    private final int W, H;

    public ParallelEngine(Config cfg) {
        this.continuous = cfg.continuous();
        this.gravityOn  = cfg.gravity();
        this.pool       = new ParticlePool(cfg.count()*2);
        this.W = cfg.width();
        this.H = cfg.height();
        spawn(cfg.count());
    }

    /* ---------- Engine implementation ---------- */
    @Override public synchronized void step(double dt){
        // recycle dead before physics (keeps the pool effective)
        particles.removeIf(p -> {
            if (p.getTTL() <= 0) { pool.recycle(p); return true; }
            return false;
        });

        if (continuous) spawn(40);

        final boolean grav = gravityOn;
        final double  g    = GRAVITY;
        final int     w    = W, h = H;

        particles.parallelStream().forEach(p -> {
            if (grav) p.applyGravity(g, dt);
            p.update(dt);
            if (p.getX() <= 0 || p.getX() >= w) p.reverseVelocityX();
            if (p.getY() <= 0 || p.getY() >= h) p.reverseVelocityY();
        });
    }

    @Override public List<Particle> particles(){ return particles; }

    /* ---------- helpers ---------- */
    private void spawn(int n){
        for(int i=0;i<n;i++){
            Particle p = pool.getParticle(); if(p==null) p = new Particle();
            p.reset(400,300,
                    (rng.nextDouble()-0.5)*200,
                    (rng.nextDouble()-0.5)*200,
                    255,
                    new java.awt.Color(rng.nextInt(256),
                            rng.nextInt(256),
                            rng.nextInt(256)));
            particles.add(p);
        }
    }
}
