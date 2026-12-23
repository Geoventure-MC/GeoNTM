package fr.geoventure.geontm.packet;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.net.GeoCoreCodec;
import fr.geoventure.geocore.net.GeoCorePayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;

/** S2C: a tracked gun holder fired the gun in {@code hand}; the client records the observer-side flash timestamp. */
public record MuzzleFlashPayload(int entityId, InteractionHand hand) implements GeoCorePayload {

    public static final GeoCoreCodec<MuzzleFlashPayload> CODEC = GeoCoreCodec.of(MuzzleFlashPayload.class,
            Ids.of(Constants.MOD_ID, "muzzle_flash"),
            (payload, buffer) -> {
                buffer.writeVarInt(payload.entityId);
                buffer.writeEnum(payload.hand);
            },
            buffer -> new MuzzleFlashPayload(buffer.readVarInt(), buffer.readEnum(InteractionHand.class)));

    @Override
    public Identifier id() {
        return CODEC.id();
    }
}
