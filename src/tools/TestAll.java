package tools;

import common.*;
import sequential.SequentialEngine;
import parallel.ParallelEngine;
import distributed.mpi.*;

import mpi.*;
import java.io.PrintWriter;
import java.util.Locale;

public final class TestAll {

    private static final int   STEPS_PER_AVG = 100;
    private static final double DT           = 0.016;

    public static void main(String[] args) throws Exception {

        /* ----------  MPI spin-up  ---------- */
        MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();

        /* ----------  Worker ranks just loop  ---------- */
        if (rank != 0) {
            // Dummy cfg – width/height not used in the worker
            MPIWorker.runLoop(new Config("dist",0,false,false,800,600,400,300));
            MPI.Finalize();
            return;
        }

        /* ----------  GUI-less benchmark on rank-0  ---------- */
        try (PrintWriter csv = new PrintWriter("fps.csv")) {

            csv.println("Particles,Seq,Par,Dist");
            for (int n = 100 ;; n += 100) {

                Config cfg = new Config("dist", n, false,false,
                        800,600,400,300);

                double fpsSeq  = avgFps(new SequentialEngine(cfg));
                double fpsPar  = avgFps(new ParallelEngine  (cfg));
                double fpsDist = avgFps(new MPIServer       (cfg));

                System.out.printf(Locale.US,
                        "Particles %d →  Seq %.1f  Par %.1f  Dist %.1f%n",
                        n, fpsSeq, fpsPar, fpsDist);

                csv.printf(Locale.US,"%d,%.1f,%.1f,%.1f%n",
                        n,fpsSeq,fpsPar,fpsDist);

                if (fpsSeq < 60 || fpsPar < 60 || fpsDist < 60) break;
            }
        }
        MPI.Finalize();
        System.out.println("Done ⇒ results in fps.csv");
    }

    private static double avgFps(Engine eng) {
        long start = System.nanoTime();
        for (int i = 0; i < STEPS_PER_AVG; i++) eng.step(DT);
        double elapsed = (System.nanoTime() - start) / 1e9;      // s
        return STEPS_PER_AVG / elapsed;
    }
}
