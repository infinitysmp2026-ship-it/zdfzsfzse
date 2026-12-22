package dev.pixy.capes.config;

import net.minecraft.resources.Identifier;

/** Exactly two capes. */
public enum CapeType {
    SHADOW("shadow", "pixycapes.cape.shadow"),
    PHANTOM("phantom", "pixycapes.cape.phantom");

    public final String id;
    public final String langKey;
    /** Path form used by ClientAsset.ResourceTexture (it adds "textures/" and ".png"). */
    public final Identifier assetId;
    /** Full path form used for GUI blits. */
    public final Identifier texturePath;

    CapeType(String id, String langKey) {
        this.id = id;
        this.langKey = langKey;
        this.assetId = Identifier.fromNamespaceAndPath("pixycapes", "cape/" + id);
        this.texturePath = Identifier.fromNamespaceAndPath("pixycapes", "textures/cape/" + id + ".png");
    }

    public static CapeType byId(String s) {
        for (CapeType t : values()) if (t.id.equalsIgnoreCase(s)) return t;
        return SHADOW;
    }
}
