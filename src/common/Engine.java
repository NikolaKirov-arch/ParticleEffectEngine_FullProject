package common;
import java.util.List;

public interface Engine {
    void step(double dt);
    List<Particle> particles();
}
