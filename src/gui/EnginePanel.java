package gui;

import common.Engine;
import common.Particle;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Swing panel that *only* renders – no physics here. */
public class EnginePanel extends JPanel {

    private final Engine engine;
    private final int particleSize = 4;
    private long titleStart = System.nanoTime();
    private int  frameCounter = 0;

    public EnginePanel(Engine eng) {
        this.engine = eng;
        setBackground(Color.BLACK);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        List<Particle> snapshot;
        synchronized (engine) { snapshot = new ArrayList<>(engine.particles()); }

        for (Particle p : snapshot) p.render(g, particleSize);

        /* FPS in window title (every second) */
        long now = System.nanoTime();
        frameCounter++;
        if (now - titleStart >= 1_000_000_000L) {
            double fps = frameCounter * 1e9 / (now - titleStart);
            Window win = SwingUtilities.getWindowAncestor(this);
            if (win instanceof Frame f)
                f.setTitle(String.format("Particle Engine (%s) – FPS %.1f, Particles %d",
                        engine.getClass().getSimpleName(), fps, engine.particles().size()));
            frameCounter = 0; titleStart = now;
        }
        repaint();
    }
}
