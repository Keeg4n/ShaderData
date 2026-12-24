package shaderdata;

import net.minecraft.entity.player.EntityPlayer;
import shaderdata.source.Source;

/** One uniform of the pack: where its value comes from and how it changes over time. */
final class Binding {
    /** What a "since" uniform holds until its source changes for the first time. */
    private static final float NEVER = 9999F;
    /** Data still arrives from the server right after joining, such changes are not events. */
    private static final int SETTLE_TICKS = 100;
    /** An exponential approach covers 95 % of the way in three time constants. */
    private static final float TIME_CONSTANTS = 3F;
    private static final float CLOSE_ENOUGH = 0.0005F;

    final String uniform;
    private final Source source;
    private final float smoothSeconds;
    private final boolean since;

    private boolean started;
    private boolean broken;
    private float target;
    private float smoothed;
    private float sinceChange = NEVER;

    Binding(String uniform, Source source, float smoothSeconds, boolean since) {
        this.uniform = uniform;
        this.source = source;
        this.smoothSeconds = smoothSeconds;
        this.since = since;
    }

    float value() {
        return since ? sinceChange : smoothed;
    }

    void sample(EntityPlayer player) {
        float read = read(player);
        if (started && read != target && player.ticksExisted > SETTLE_TICKS) sinceChange = 0F;
        target = read;
        if (!started) smoothed = read;
        started = true;
    }

    void advance(float seconds) {
        sinceChange = Math.min(NEVER, sinceChange + seconds);
        float left = target - smoothed;
        if (smoothSeconds <= 0F || Math.abs(left) < CLOSE_ENOUGH) {
            smoothed = target;
        } else {
            smoothed += left * (1F - (float) Math.exp(-TIME_CONSTANTS * seconds / smoothSeconds));
        }
    }

    /** A source that fails, for example after an update of the mod it reads, is switched off and never breaks the game. */
    private float read(EntityPlayer player) {
        if (broken) return 0F;
        try {
            float read = source.read(player);
            return Float.isNaN(read) || Float.isInfinite(read) ? 0F : read;
        } catch (RuntimeException | LinkageError e) {
            broken = true;
            ShaderData.LOG.error("Uniform " + uniform + " is switched off, its source failed", e);
            return 0F;
        }
    }
}
