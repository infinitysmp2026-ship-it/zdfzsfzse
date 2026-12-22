package dev.pixy.capes.physics;

import net.minecraft.util.Mth;

/**
 * Lightweight damped-spring cape simulation.
 *
 * Drives the three values vanilla's cape layer uses (flap, lean, lean2, all in degrees)
 * toward targets derived from the avatar's motion. Time is measured in game ticks
 * (tickCount + partialTick), so it freezes correctly when a Flashback replay is paused
 * and stays deterministic during frame-by-frame export.
 */
public final class CapeSpring {
    // Underdamped spring: period ~13 ticks, damping ratio ~0.55 (soft single overshoot, then settle).
    private static final float STIFFNESS = 0.25f;
    private static final float DAMPING = 0.55f;
    private static final float MAX_STEP = 0.5f;      // sub-step size in ticks (stability)
    private static final float MAX_GAP = 8.0f;       // larger time jumps = replay seek / teleport -> reset

    private float flap, flapV, lean, leanV, lean2, lean2V;
    private float lastTime = Float.NaN;
    private float lastYaw;
    private int ownerId = Integer.MIN_VALUE;

    public float flap() { return flap; }
    public float lean() { return lean; }
    public float lean2() { return lean2; }

    public void reset(float tf, float tl, float t2) {
        flap = tf; lean = tl; lean2 = t2; flapV = leanV = lean2V = 0;
    }

    /**
     * @param time     tickCount + partialTick of the avatar
     * @param entityId detects a different entity (replay switches, respawn) and resets
     * @param vx,vy,vz per-tick velocity (pos - posOld)
     * @param yaw      interpolated body yaw in degrees
     */
    public void step(int entityId, float time, double vx, double vy, double vz, float yaw,
                     float walkSpeed, float walkPos, boolean crouching) {
        // --- targets (degrees) ---
        double yr = Math.toRadians(yaw);
        double sin = Math.sin(yr), cos = Math.cos(yr);
        double forward = -vx * sin + vz * cos;      // + = moving the way the body faces
        double left = vx * cos + vz * sin;          // + = moving to the avatar's left

        float tLean = (float) (forward * 100.0);    // backward-trailing when moving forward
        if (forward > 0.22) tLean += (float) ((forward - 0.22) * 450.0);  // sprint = noticeably more streaming
        tLean = Mth.clamp(tLean, -15f, 70f);

        float tFlap = Mth.clamp((float) (-vy * 40.0), -6f, 32f);
        tFlap += Mth.sin(walkPos * 1.3324f) * 9f * Mth.clamp(walkSpeed, 0f, 1f);   // gentle walking sway
        if (crouching) tFlap += 25f;

        float yawRate = Mth.wrapDegrees(yaw - lastYaw);
        float tLean2 = Mth.clamp((float) (left * 100.0) + yawRate * 0.6f, -35f, 35f);

        // --- time handling ---
        float dt = time - lastTime;
        if (Float.isNaN(lastTime) || ownerId != entityId || dt < 0 || dt > MAX_GAP) {
            reset(tFlap, tLean, tLean2);
            lastTime = time; lastYaw = yaw; ownerId = entityId;
            return;
        }
        if (dt == 0) return;                         // paused: freeze exactly
        lastTime = time; lastYaw = yaw;

        // --- integrate (semi-implicit Euler, sub-stepped) ---
        int n = Math.max(1, (int) Math.ceil(dt / MAX_STEP));
        float h = dt / n;
        for (int i = 0; i < n; i++) {
            flapV  += (STIFFNESS * (tFlap  - flap)  - DAMPING * flapV)  * h;
            leanV  += (STIFFNESS * (tLean  - lean)  - DAMPING * leanV)  * h;
            lean2V += (STIFFNESS * (tLean2 - lean2) - DAMPING * lean2V) * h;
            flapV = Mth.clamp(flapV, -12f, 12f); leanV = Mth.clamp(leanV, -12f, 12f); lean2V = Mth.clamp(lean2V, -12f, 12f);
            flap += flapV * h; lean += leanV * h; lean2 += lean2V * h;
        }
        // --- anti-clipping: vanilla applies angle = 6 + lean/2 + flap; never let it go through the back ---
        float angle = 6f + lean / 2f + flap;
        if (angle < 2f) flap += 2f - angle;
    }
}
