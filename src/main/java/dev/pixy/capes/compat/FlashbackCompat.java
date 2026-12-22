package dev.pixy.capes.compat;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Flashback replays the recorded player as a normal avatar entity through the vanilla AvatarRenderer,
 * so the renderer mixin already covers playback and export. This class only reports presence;
 * the mod has no compile-time or runtime dependency on Flashback.
 */
public final class FlashbackCompat {
    public static final boolean PRESENT = FabricLoader.getInstance().isModLoaded("flashback");
    private FlashbackCompat() {}
}
