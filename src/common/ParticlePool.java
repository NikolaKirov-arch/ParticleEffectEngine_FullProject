package common;

import java.util.concurrent.ConcurrentLinkedQueue;

public class ParticlePool {
    private final ConcurrentLinkedQueue<Particle> pool = new ConcurrentLinkedQueue<>();
    public ParticlePool(int size) { for (int i = 0; i < size; i++) pool.add(new Particle()); }
    public Particle getParticle()  { return pool.poll(); }   // null if empty
    public void recycle(Particle p){ pool.offer(p); }
}
