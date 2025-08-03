package distributed.mpi;

import common.*;
import mpi.*;

public class MPIWorker {

    public static void runLoop(Config cfg) throws Exception {
        final double dt = 0.016, G = 50;

        while (true) {
            Object[] recv = new Object[1];
            MPI.COMM_WORLD.Recv(recv, 0, 1, MPI.OBJECT, 0, 0);

            if (recv[0] == null) {
                MPI.COMM_WORLD.Send(recv, 0, 1, MPI.OBJECT, 0, 1);  // echo null
                continue;
            }
            ParticleSlice s = (ParticleSlice) recv[0];
            for (Particle p : s.data) {
                if (cfg.gravity()) p.applyGravity(G, dt);
                p.update(dt);
                if (p.getX() <= 0 || p.getX() >= cfg.width())  p.reverseVelocityX();
                if (p.getY() <= 0 || p.getY() >= cfg.height()) p.reverseVelocityY();
            }
            MPI.COMM_WORLD.Send(new Object[]{s}, 0, 1, MPI.OBJECT, 0, 1);
        }
    }
}
