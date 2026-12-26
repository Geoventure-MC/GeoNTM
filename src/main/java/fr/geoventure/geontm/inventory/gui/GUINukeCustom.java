package fr.geoventure.geontm.inventory.gui;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.inventory.container.ContainerNukeCustom;
import fr.geoventure.geontm.tileentity.bomb.TileEntityNukeCustom;
import fr.geoventure.geontm.explosion.ExplosionNukeCustom;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.gui.CompatContainerScreen;
import fr.geoventure.geocore.gui.GuiDraw;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 1.7 {@code GUINukeCustom}: the 9x3 grid over the "gun bomb" schematic. The lit stage icon is the highest
 * stage present (anti-mass > schrabidium > antimatter > thermonuclear > nuclear > TNT); the salted icon lights
 * only for a plain nuclear/thermonuclear device. Hovering a stage icon shows its level, adjusted level and caps.
 */
public class GUINukeCustom extends CompatContainerScreen<ContainerNukeCustom> {

    protected static final Identifier TEXTURE = Ids.of("geontm", "textures/gui/weapon/gunbombschematic.png");

    public GUINukeCustom(ContainerNukeCustom menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 222);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        GuiDraw.text(graphics, font, title, imageWidth / 2 - font.width(title) / 2, 6, 0xFF404040, false);
        GuiDraw.text(graphics, font, playerInventoryTitle, 8, imageHeight - 96 + 2, 0xFF404040, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        GuiDraw.blit(graphics, TEXTURE, leftPos, topPos, 0F, 0F, imageWidth, imageHeight, 256, 256);
        TileEntityNukeCustom bomb = menu.getCustom();
        if (bomb == null) return;

        if (bomb.euph > 0) GuiDraw.blit(graphics, TEXTURE, leftPos + 142, topPos + 89, 176F, 108F, 18, 18, 256, 256);
        else if (bomb.schrab > 0) GuiDraw.blit(graphics, TEXTURE, leftPos + 106, topPos + 89, 176F, 90F, 18, 18, 256, 256);
        else if (bomb.amat > 0) GuiDraw.blit(graphics, TEXTURE, leftPos + 70, topPos + 89, 176F, 54F, 18, 18, 256, 256);
        else if (bomb.hydro > 0) GuiDraw.blit(graphics, TEXTURE, leftPos + 52, topPos + 89, 176F, 36F, 18, 18, 256, 256);
        else if (bomb.nuke > 0) GuiDraw.blit(graphics, TEXTURE, leftPos + 34, topPos + 89, 176F, 18F, 18, 18, 256, 256);
        else if (bomb.tnt > 0) GuiDraw.blit(graphics, TEXTURE, leftPos + 16, topPos + 89, 176F, 0F, 18, 18, 256, 256);

        if (bomb.dirty > 0 && bomb.nuke > 0 && bomb.amat == 0 && bomb.schrab == 0 && bomb.euph == 0) {
            GuiDraw.blit(graphics, TEXTURE, leftPos + 88, topPos + 89, 176F, 72F, 18, 18, 256, 256);
        }
    }

    @Override
    protected void extractOwnTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        TileEntityNukeCustom bomb = menu.getCustom();
        if (bomb == null) return;

        if (legacyHover(16, 89, mouseX, mouseY)) {
            tooltip(graphics, mouseX, mouseY,
                    ChatFormatting.YELLOW + Txt.s("geontm.txt.conventional_explosives_level") + bomb.tnt + "/" + Math.min(bomb.tnt, ExplosionNukeCustom.MAX_TNT) + ")",
                    Txt.s("geontm.txt.caps_at") + ExplosionNukeCustom.MAX_TNT,
                    Txt.s("geontm.txt.n_like_above_level_75"),
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.goes_boom"));
        } else if (legacyHover(34, 89, mouseX, mouseY)) {
            tooltip(graphics, mouseX, mouseY,
                    ChatFormatting.YELLOW + Txt.s("geontm.txt.nuclear_level") + bomb.nuke + "/" + bomb.getNukeAdj() + ")",
                    Txt.s("geontm.txt.requires_tnt_level_16"),
                    Txt.s("geontm.txt.caps_at") + ExplosionNukeCustom.MAX_NUKE,
                    Txt.s("geontm.txt.has_fallout"),
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.now_i_am_become_death_destroyer_of_worlds"));
        } else if (legacyHover(52, 89, mouseX, mouseY)) {
            tooltip(graphics, mouseX, mouseY,
                    ChatFormatting.YELLOW + Txt.s("geontm.txt.thermonuclear_level") + bomb.hydro + "/" + bomb.getHydroAdj() + ")",
                    Txt.s("geontm.txt.requires_nuclear_level_100"),
                    Txt.s("geontm.txt.caps_at") + ExplosionNukeCustom.MAX_HYDRO,
                    Txt.s("geontm.txt.reduces_added_fallout_by_salted_stage_by_75p"),
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.and_for_my_next_trick_i_ll_make"),
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.the_island_of_elugelab_disappear"));
        } else if (legacyHover(70, 89, mouseX, mouseY)) {
            tooltip(graphics, mouseX, mouseY,
                    ChatFormatting.YELLOW + Txt.s("geontm.txt.antimatter_level") + bomb.amat + "/" + bomb.getAmatAdj() + ")",
                    Txt.s("geontm.txt.requires_nuclear_level_50"),
                    Txt.s("geontm.txt.caps_at") + ExplosionNukeCustom.MAX_AMAT,
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.antimatter_balefire_whatever"));
        } else if (legacyHover(88, 89, mouseX, mouseY)) {
            tooltip(graphics, mouseX, mouseY,
                    ChatFormatting.YELLOW + Txt.s("geontm.txt.salted_level") + bomb.dirty + "/" + Math.min(bomb.dirty, ExplosionNukeCustom.MAX_DIRTY) + ")",
                    Txt.s("geontm.txt.extends_fallout_of_nuclear_and"),
                    Txt.s("geontm.txt.thermonuclear_stages"),
                    Txt.s("geontm.txt.caps_at_100"),
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.not_to_be_confused_with_tablesalt"));
        } else if (legacyHover(106, 89, mouseX, mouseY)) {
            tooltip(graphics, mouseX, mouseY,
                    ChatFormatting.YELLOW + Txt.s("geontm.txt.schrabidium_level") + bomb.schrab + "/" + bomb.getSchrabAdj() + ")",
                    Txt.s("geontm.txt.requires_nuclear_level_50"),
                    Txt.s("geontm.txt.caps_at") + ExplosionNukeCustom.MAX_SCHRAB,
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.for_the_hundredth_time"),
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.you_can_t_bypass_these_caps"));
        } else if (legacyHover(142, 89, mouseX, mouseY)) {
            tooltip(graphics, mouseX, mouseY,
                    ChatFormatting.YELLOW + Txt.s("geontm.txt.ice_cream_level_unknown"),
                    ChatFormatting.ITALIC + Txt.s("geontm.txt.probably_not_ice_cream_but_the_label_came_of"));
        }
    }

    /** 1.7 {@code drawCustomInfoStat}: closed lower / open upper bound on x, the reverse on y, 18x18. */
    protected boolean legacyHover(int x, int y, int mouseX, int mouseY) {
        return leftPos + x <= mouseX && leftPos + x + 18 > mouseX && topPos + y < mouseY && topPos + y + 18 >= mouseY;
    }

    protected void tooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, String... lines) {
        List<Component> components = new ArrayList<>(lines.length);
        for (String line : lines) components.add(Component.literal(line));
        GuiDraw.tooltip(graphics, font, components, Optional.empty(), mouseX, mouseY);
    }
}
