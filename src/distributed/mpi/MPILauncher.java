package distributed.mpi;
import common.*;
import gui.EnginePanel;
import mpi.*;

import javax.swing.*;

public final class MPILauncher{
    public static void main(String[] args) throws Exception {
        Config cfg = Config.parse(args);
        MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();

        if (rank == 0) {
            // ---------- GUI host ----------
            Engine engine = new MPIServer(cfg);

            /* -------- physics thread (60 Hz) -------- */
            java.util.concurrent.ScheduledExecutorService physicsExec =
                    java.util.concurrent.Executors.newSingleThreadScheduledExecutor();

            physicsExec.scheduleAtFixedRate(() -> engine.step(0.016),
                    0, 16, java.util.concurrent.TimeUnit.MILLISECONDS);

            /* normal Swing setup */
            EnginePanel p = new EnginePanel(engine);
            javax.swing.JFrame f = new javax.swing.JFrame();
            f.add(p);
            f.setSize(cfg.width(), cfg.height());
            f.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            f.setVisible(true);
        } else {
            MPIWorker.runLoop(cfg);          // workers keep looping and updating slices
        }
        MPI.Finalize();
    }
}
