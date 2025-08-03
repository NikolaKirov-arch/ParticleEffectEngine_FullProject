import common.Config;
import common.Engine;
import gui.EnginePanel;
import sequential.SequentialEngine;
import parallel.ParallelEngine;

import javax.swing.*;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        /* ---------- parse CLI flags ---------- */
        Config cfg = Config.parse(args);

        /* ---------- choose  engine ---------- */
        Engine engine = switch (cfg.mode()) {
            case "par"  -> new ParallelEngine(cfg);
            case "dist" -> throw new IllegalStateException(
                    "MPI launcher will start the distributed mode");
            default     -> new SequentialEngine(cfg);
        };
        if (!cfg.mode().equals("seq")) {
            var physicsExec = Executors.newScheduledThreadPool(
                    Runtime.getRuntime().availableProcessors());
            physicsExec.scheduleAtFixedRate(() -> engine.step(0.016), 0, 16, TimeUnit.MILLISECONDS);
        }
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Particle Engine (" + cfg.mode() + ")");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(new EnginePanel(engine));
            f.setSize(cfg.width(), cfg.height());
            f.setVisible(true);
        });
    }
}
