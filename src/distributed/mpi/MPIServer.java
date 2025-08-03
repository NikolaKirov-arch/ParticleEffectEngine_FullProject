package distributed.mpi;

import common.*;
import mpi.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MPIServer implements Engine {
    private static final int SLICE = 4_000;
    private final int W, H;
    private final List<Particle> particles = new ArrayList<>();
    private final ParticlePool pool;
    private final boolean continuous, gravityOn;
    private final double velRange = 200;
    private final Random rng = new Random();

    public MPIServer(Config cfg) {
        this.W = cfg.width();
        this.H = cfg.height();
        this.continuous = cfg.continuous();
        this.gravityOn  = cfg.gravity();
        pool = new ParticlePool(cfg.count() * 2);
        spawn(cfg.count());
    }

    /* ---------- Engine interface ---------- */
    @Override public synchronized void step(double dt) {
        /* A  cleanup + spawn */
        for (int i = particles.size() - 1; i >= 0; i--)
            if (particles.get(i).getTTL() <= 0) pool.recycle(particles.remove(i));
        if (continuous) spawn(40);

        int world = MPI.COMM_WORLD.Size();

        /* B  send work slices */
        int from = 0;
        for (int rank = 1; rank < world; rank++) {
            if (from >= particles.size()) {
                MPI.COMM_WORLD.Send(new Object[]{null}, 0, 1, MPI.OBJECT, rank, 0);
            } else {
                int to = Math.min(from + SLICE, particles.size());
                Particle[] slice = particles.subList(from, to).toArray(new Particle[0]);
                MPI.COMM_WORLD.Send(
                        new Object[]{new ParticleSlice(from, to, slice)},
                        0, 1, MPI.OBJECT, rank, 0);
                from = to;
            }
        }

        /* C  receive updated slices */
        for (int rank = 1; rank < world; rank++) {
            Object[] recv = new Object[1];
            MPI.COMM_WORLD.Recv(recv, 0, 1, MPI.OBJECT, rank, 1);
            if (recv[0] == null) continue;
            ParticleSlice s = (ParticleSlice) recv[0];
            for (int i = 0; i < s.data.length; i++)
                particles.set(s.from + i, s.data[i]);
        }
    }

    @Override public List<Particle> particles() { return particles; }

    /* ---------- helper ---------- */
    private void spawn(int n) {
        for (int i = 0; i < n; i++) {
            Particle p = pool.getParticle(); if (p == null) p = new Particle();
            p.reset(W / 2., H / 2.,
                    (rng.nextDouble() - 0.5) * velRange,
                    (rng.nextDouble() - 0.5) * velRange,
                    255,
                    new Color(rng.nextInt(256), rng.nextInt(256), rng.nextInt(256)));
            particles.add(p);
        }
    }
}
