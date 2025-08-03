package distributed.mpi;
import common.Particle;

import java.io.Serializable;

public final class ParticleSlice implements Serializable{
    public final int from,to;
    public       Particle[] data;
    public ParticleSlice(int from,int to,Particle[] data){this.from=from;this.to=to;this.data=data;}
}
