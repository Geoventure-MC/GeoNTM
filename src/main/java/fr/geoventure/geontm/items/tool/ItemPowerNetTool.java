package fr.geoventure.geontm.items.tool;

import fr.geoventure.geontm.api.energymk2.CableData;
import fr.geoventure.geontm.api.energymk2.IEnergyConductorMK2;
import fr.geoventure.geontm.api.energymk2.PowerGraph;
import fr.geoventure.geontm.blocks.multiblock.MultiblockSurface;
import fr.geoventure.geontm.particle.helper.GeoNtmEffectNT;
import fr.geoventure.geontm.uninos.PortNet;
import fr.geoventure.geontm.uninos.graph.NodeNetwork;
import fr.geoventure.geontm.util.BobMathUtil;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 1.7 {@code ItemPowerNetTool}, the Cable Network Analysis Tool: right-click a conductor and the diagnostic of
 * its power net goes to chat - the net's id (its identity hash), link count, and the last round's provider and
 * receiver counts and flow.
 *
 * <p>Every link of the net (each node and every cell of every segment, 1.7's {@code link.positions}) also gets the
 * yellow floating net id 1.5 blocks above it ({@code debug} text particle, scale 0.5), sent to players within 20 blocks
 * of that link.
 */
public class ItemPowerNetTool extends CompatItem {

    protected static final int radius = 20;

    public ItemPowerNetTool(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        BlockPos core = MultiblockSurface.coreOfAny(world, pos);
        if (core != null) pos = core;

        BlockEntity te = world.getBlockEntity(pos);
        if (world.isClientSide()) return InteractionResult.SUCCESS;
        if (!(te instanceof IEnergyConductorMK2) || player == null) return InteractionResult.TRY_WITH_EMPTY_HAND;

        ServerLevel server = (ServerLevel) world;
        NodeNetwork<CableData> net = PowerGraph.get(server).networkAt(pos.asLong());
        if (net != null) {
            String id = Integer.toHexString(net.hashCode());
            say(player, Component.translatable("geontm.txt.start_of_diagnostic_for_network", String.valueOf(id)), ChatFormatting.GOLD);
            say(player, Component.translatable("geontm.txt.links", String.valueOf(net.size())), ChatFormatting.YELLOW);
            PortNet<CableData> last = net.portNet;
            say(player, Component.translatable("geontm.txt.providers", String.valueOf(last == null ? 0 : last.providerEntries.size())), ChatFormatting.YELLOW);
            say(player, Component.translatable("geontm.txt.receivers", String.valueOf(last == null ? 0 : last.receiverEntries.size())), ChatFormatting.YELLOW);
            say(player, Component.translatable("geontm.txt.last_flow_he_t", String.valueOf(BobMathUtil.format(net.tracker))), ChatFormatting.YELLOW);
            say(player, Component.translatable("geontm.txt.end_of_diagnostic_for_network", String.valueOf(id)), ChatFormatting.GOLD);
            Set<Long> links = new LinkedHashSet<>();
            for (var node : net.nodes) links.add(node.posKey);
            for (var segment : net.segments) for (int i = 0; i < segment.cellCount(); i++) links.add(segment.cellAt(i));
            for (long key : links) {
                BlockPos link = BlockPos.of(key);
                CompoundTag data = new CompoundTag();
                data.putInt("color", 0xffff00);
                data.putFloat("scale", 0.5F);
                data.putString("text", id);
                GeoNtmEffectNT.DebugText.send(server, link.getX() + 0.5, link.getY() + 1.5,
                        link.getZ() + 0.5, data, radius);
            }
        } else {
            say(player, Component.translatable("geontm.txt.error_no_network_found"), ChatFormatting.RED);
        }
        return InteractionResult.SUCCESS;
    }

    protected static void say(Player player, Component text, ChatFormatting color) {
        player.sendSystemMessage(text.copy().withStyle(color));
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> list,
                                         TooltipFlag flag) {
        list.add(Component.translatable("geontm.txt.right_click_cable_to_analyze_the_power_net").withStyle(ChatFormatting.RED));
        list.add(Component.translatable("geontm.txt.links_cables_poles_etc_are_yellow").withStyle(ChatFormatting.RED));
        list.add(Component.translatable("geontm.txt.subscribers_any_receiver_are_blue").withStyle(ChatFormatting.RED));
        list.add(Component.translatable("geontm.txt.links_with_mismatching_network_info_bugged_a").withStyle(ChatFormatting.RED));
        list.add(Component.translatable("geontm.txt.displays_stats_such_as_link_and_subscriber_c").withStyle(ChatFormatting.RED));
        list.add(Component.translatable("geontm.txt.proxies_are_connection_points_for_multiblock").withStyle(ChatFormatting.RED));
        list.add(Component.translatable("geontm.txt.particles_only_spawn_in_a_block_radius", String.valueOf(radius)).withStyle(ChatFormatting.RED));
    }
}
