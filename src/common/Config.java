package common;

/** Command-line configuration shared by every engine. */
public record Config(
        String  mode,          // seq | par | dist
        int     count,         // particles per burst
        boolean continuous,    // emit over time
        boolean gravity,       // turn on gravity
        int     width,         // window width
        int     height,        // window height
        int     emitterX,      // emitter XY
        int     emitterY
) {
    /* ---------- defaults ---------- */
    private static final String  D_MODE = "seq";
    private static final int     D_COUNT = 1000;
    private static final boolean D_CONT = false, D_GRAV = false;
    private static final int     D_W = 800, D_H = 600, D_EX = 400, D_EY = 300;

    /** Parse CLI flags into a Config object. */
    public static Config parse(String[] args) {
        String  mode = D_MODE;  int count = D_COUNT;
        boolean cont = D_CONT;  boolean grav = D_GRAV;
        int w = D_W, h = D_H, ex = D_EX, ey = D_EY;

        for (String a : args) {
            if      (a.startsWith("--mode="))      mode  = a.substring(7);
            else if (a.startsWith("--count="))     count = Integer.parseInt(a.substring(8));
            else if (a.equals("--continuous"))     cont  = true;
            else if (a.equals("--gravity"))        grav  = true;
            else if (a.startsWith("--width="))     w     = Integer.parseInt(a.substring(8));
            else if (a.startsWith("--height="))    h     = Integer.parseInt(a.substring(9));
            else if (a.startsWith("--emitterX="))  ex    = Integer.parseInt(a.substring(11));
            else if (a.startsWith("--emitterY="))  ey    = Integer.parseInt(a.substring(11));
        }
        return new Config(mode, count, cont, grav, w, h, ex, ey);
    }
}
