package dev.pixy.capes.client;

import dev.pixy.capes.compat.WaveyCapesCompat;
import dev.pixy.capes.config.CapeType;
import dev.pixy.capes.config.PixyConfig;
import dev.pixy.capes.physics.CapeSpring;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * Applies the cosmetic cape + physics to the local user's avatar.
 *
 * Identification is by profile UUID, NOT by "is local player entity". Flashback replays render the
 * recorded player as a separate entity that carries the real UUID, and it goes through the same
 * AvatarRenderer, so this one path covers live play and replay playback/export.
 */
public final class CapeManager {
    private static final Map<CapeType, ClientAsset.ResourceTexture> TEXTURES = new EnumMap<>(CapeType.class);
    private static final CapeSpring SPRING = new CapeSpring();

    static {
        for (CapeType t : CapeType.values()) TEXTURES.put(t, new ClientAsset.ResourceTexture(t.assetId));
    }

    private CapeManager() {}

    private static PlayerSkin lastIn, lastOut;
    private static ClientAsset.ResourceTexture lastTex;
    private static boolean loggedHook;

    /** Returns the skin with the Pixy cape swapped in for the local account, otherwise the skin unchanged. */
    public static PlayerSkin skinFor(UUID id, PlayerSkin orig) {
        PixyConfig cfg = PixyConfig.get();
        if (orig == null || !cfg.enabled) return orig;
        UUID self = Minecraft.getInstance().getUser().getProfileId();
        if (self == null || !self.equals(id)) return orig;
        ClientAsset.ResourceTexture tex = TEXTURES.get(cfg.capeType());
        if (orig.cape() == tex) return orig;
        if (orig == lastIn && tex == lastTex) return lastOut;
        if (!loggedHook) { loggedHook = true; System.out.println("[PIXY Capes] skin hook active (cape supplied at skin source)"); }
        PlayerSkin out = new PlayerSkin(orig.body(), tex, orig.elytra(), orig.model(), orig.secure());
        lastIn = orig; lastTex = tex; lastOut = out;
        return out;
    }

    public static void apply(Avatar avatar, AvatarRenderState state, float partialTick) {
        PixyConfig cfg = PixyConfig.get();
        if (!cfg.enabled) return;
        UUID self = Minecraft.getInstance().getUser().getProfileId();
        if (self == null || !self.equals(avatar.getUUID())) return;
        if (state.isInvisible) return;

        LivingEntity e = (LivingEntity) avatar;

        // 1) make sure the render state carries the Pixy cape (no-op when the skin hook already supplied it)
        state.skin = skinFor(avatar.getUUID(), state.skin);

        // Show the cape even if the account owns no cape / the skin's cape part is off.
        state.showCape = true;

        // Vanilla never draws the cape while an elytra is worn. The 2-px-thick double wings are what looked
        // bulky, so depending on the mode we don't draw them and let the thin cape show instead.
        // (Only the elytra is hidden: ordinary chestplates are untouched and the cape draws over them.)
        if (state.chestEquipment.is(Items.ELYTRA)) {
            int m = cfg.elytraMode;
            if (m == 2 || (m == 1 && !e.isFallFlying())) state.chestEquipment = ItemStack.EMPTY;
        }

        // 2) movement. With WaveyCapes installed it owns the cape physics; otherwise use Pixy's spring.
        if (WaveyCapesCompat.PRESENT) return;
        float time = e.tickCount + partialTick;
        double vx = e.getX() - e.xo, vy = e.getY() - e.yo, vz = e.getZ() - e.zo;
        float yaw = Mth.rotLerp(partialTick, e.yBodyRotO, e.yBodyRot);
        SPRING.step(e.getId(), time, vx, vy, vz, yaw,
                e.walkAnimation.speed(partialTick), e.walkAnimation.position(partialTick), e.isCrouching());
        state.capeFlap = SPRING.flap();
        state.capeLean = SPRING.lean();
        state.capeLean2 = SPRING.lean2();
    }
}
