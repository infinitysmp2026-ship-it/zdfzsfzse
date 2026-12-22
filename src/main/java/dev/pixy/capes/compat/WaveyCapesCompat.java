package dev.pixy.capes.compat;

import net.fabricmc.loader.api.FabricLoader;

/**
 * WaveyCapes replaces the vanilla cape layer with its own bent-cape renderer and its own physics. It draws
 * whatever cape texture the player's skin reports, which is how mods like Fabric Capes / MinecraftCapes work
 * with it. So Pixy supplies the cape through the skin (see AbstractClientPlayerMixin) and lets WaveyCapes do the
 * movement. When WaveyCapes is present Pixy's own spring is not used, so nothing is simulated or drawn twice.
 */
public final class WaveyCapesCompat {
    public static final boolean PRESENT = FabricLoader.getInstance().isModLoaded("waveycapes");
    private WaveyCapesCompat() {}
}
