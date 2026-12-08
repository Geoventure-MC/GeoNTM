package fr.geoventure.geontm.client.render;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geontm.client.model.WavefrontObj;
import fr.geoventure.geontm.tileentity.machine.TileEntityMachineTrackingRadar;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.render.CompatRenderState;
import fr.geoventure.geocore.render.gem.Gem;
import fr.geoventure.geocore.render.gem.GemBER;
import fr.geoventure.geocore.render.gem.Surface;
import net.minecraft.world.phys.Vec3;

/**
 * 1.7 {@code RenderTrackingRadar}: {@code T(0.5, 0, 0.5) Ry(90)}, the base, then the mount turned by the yaw and
 * the dish tilted by {@code lift + 90} about X through the pivot at y 9.375.
 */
public final class RenderTrackingRadar extends GemBER<TileEntityMachineTrackingRadar, RenderTrackingRadar.State> {

    public static final class State extends CompatRenderState {
        public float rot;
        public float lift;
    }

    private final WavefrontObj model = WavefrontObj.load(Ids.of(Constants.MOD_ID, "models/machines/tracking_radar.obj"), false);
    private final Surface skin = Surface.cutoutCull(Constants.MOD_ID + ":textures/models/machines/tracking_radar.png");

    @Override
    protected void setup(Gem.Model<State> declaration) {
        Gem.Part<State> root = declaration.offScreen().viewDistance(256).joint()
                .translate(0.5F, 0F, 0.5F)
                .rotate(Gem.Axes.Y, 90F);
        root.child(model.part("Base"), skin);
        Gem.Part<State> mount = root.joint().angle(Gem.Axes.Y, state -> state.rot);
        mount.child(model.part("Mount"), skin);
        mount.child(model.part("Dish"), skin)
                .spin(Gem.Axes.X, 0F, 9.375F, 0F, state -> state.lift + 90F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extract(TileEntityMachineTrackingRadar radar, State state, float partialTicks, Vec3 cameraPosition) {
        state.rot = radar.prevRot + (radar.rot - radar.prevRot) * partialTicks;
        state.lift = radar.prevLift + (radar.lift - radar.prevLift) * partialTicks;
    }
}
