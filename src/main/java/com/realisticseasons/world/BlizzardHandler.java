package com.realisticseasons.world;

import com.realisticseasons.Season;
import com.realisticseasons.SeasonConfig;
import com.realisticseasons.SeasonState;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/** Winter + thunderstorm = blizzard. Unsheltered survival players slowly freeze. */
public final class BlizzardHandler {
    private static final int GRACE = 200;      // 10 s
    private static final int INTERVAL = 60;    // half a heart every 3 s
    private static final Map<UUID, Integer> EXPOSURE = new HashMap<>();

    private BlizzardHandler() {}

    public static void tick(ServerLevel level) {
        if (!SeasonConfig.is("blizzardDamage") || SeasonState.season() != Season.WINTER
                || !level.isRaining() || !level.isThundering()) {
            EXPOSURE.clear();
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || sheltered(level, player)) {
                EXPOSURE.remove(player.getUUID());
                continue;
            }
            int ticks = EXPOSURE.merge(player.getUUID(), 1, Integer::sum);
            if (ticks % 40 == 0) {
                player.displayClientMessage(Component.translatable("message.realisticseasons.freezing"), true);
            }
            if (ticks > GRACE && ticks % INTERVAL == 0) {
                player.hurtServer(level, level.damageSources().freeze(), 1.0F);
            }
        }
    }

    private static boolean sheltered(ServerLevel level, ServerPlayer player) {
        BlockPos head = BlockPos.containing(player.getEyePosition());
        // A roof (glass counts), a warm light source, a mild biome or full leather armour.
        if (level.getHeight(Heightmap.Types.MOTION_BLOCKING, head.getX(), head.getZ()) > head.getY()) return true;
        if (level.getBrightness(LightLayer.BLOCK, head) >= 10) return true;
        if (level.getBiome(head).value().getPrecipitationAt(head, level.getSeaLevel()) != Biome.Precipitation.SNOW) {
            return true;
        }
        return player.getItemBySlot(EquipmentSlot.HEAD).is(Items.LEATHER_HELMET)
                && player.getItemBySlot(EquipmentSlot.CHEST).is(Items.LEATHER_CHESTPLATE)
                && player.getItemBySlot(EquipmentSlot.LEGS).is(Items.LEATHER_LEGGINGS)
                && player.getItemBySlot(EquipmentSlot.FEET).is(Items.LEATHER_BOOTS);
    }
}
