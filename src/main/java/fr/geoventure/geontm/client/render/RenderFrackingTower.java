package fr.geoventure.geontm.client.render;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geontm.client.model.WavefrontObj;
import fr.geoventure.geontm.tileentity.machine.oil.TileEntityMachineFrackingTower;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.render.gem.Gem;
import fr.geoventure.geocore.render.gem.Surface;

import java.util.Set;

/** 1.7 {@code RenderFrackingTower}: the tower, and a silver pipe stub out of the core's four sides, where its ports are. */
public final class RenderFrackingTower extends MachineObjRenderer<TileEntityMachineFrackingTower> {

    private final WavefrontObj pipe = WavefrontObj.load(Ids.of(Constants.MOD_ID, "models/blocks/pipe_neo.obj"));

    public RenderFrackingTower() {
        super(180F, 1F, new ModelDef(Ids.of(Constants.MOD_ID, "models/machines/fracking_tower.obj"),
                Ids.of(Constants.MOD_ID, "textures/models/machines/fracking_tower.png"), true));
        ignoreFacing();
    }

    @Override
    protected void setup(Gem.Model<MachineRenderState> declaration) {
        super.setup(declaration);
        declaration.part(pipe.parts(Set.of("pX", "nX", "pZ", "nZ"), false),
                        Surface.cutoutNoCull(Constants.MOD_ID + ":textures/blocks/pipe_silver.png"))
                .translate(0.5F, 0.5F, 0.5F)
                .rotate(Gem.Axes.Y, 180F);
    }
}
