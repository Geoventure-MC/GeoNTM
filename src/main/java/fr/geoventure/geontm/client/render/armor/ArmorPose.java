package fr.geoventure.geontm.client.render.armor;

import fr.geoventure.geocore.render.HumanoidPose;
import fr.geoventure.geocore.world.ArmorSlot;
import org.jspecify.annotations.Nullable;

/** What a worn suit's declaration reads: one model for all four slots, replayed once per slot. */
public final class ArmorPose {

    public ArmorSlot slot;
    public HumanoidPose wearer;
    /** Set while only the sleeves are drawn on a first-person view's arms; the wearer is then null. */
    public ArmorRenderer.@Nullable ArmFrames arms;
}
