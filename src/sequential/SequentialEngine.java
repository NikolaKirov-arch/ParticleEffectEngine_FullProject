package sequential;

import common.Config;
import common.Engine;
import common.Particle;

import java.util.List;

/** Wraps ParticleEffect so it fits the Engine interface. */
public class SequentialEngine implements Engine {
    private final ParticleEffect core;

    public SequentialEngine(Config cfg) {
        core = new ParticleEffect(cfg);
    }

    @Override public synchronized void step(double dt)               { core.updateParticles(dt); }
    @Override public List<Particle> particles()         { return core.getParticles(); }

    /** Existing JPanel for Swing GUI (not used in EnginePanel now) */
    public ParticleEffect panel()                       { return core; }
}
