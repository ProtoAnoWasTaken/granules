package com.protoano.granules.item;

import com.protoano.granules.sleep.UnsafeSleep;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

public final class CharterItem extends Item {
    private static final List<Preview> PREVIEWS = new ArrayList<>();

    public CharterItem(Properties properties) {
        super(properties);
    }

    public static void initialize() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> PREVIEWS.clear());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            PREVIEWS.removeIf(preview -> preview.expiry() <= preview.level().getGameTime());
            for (Preview preview : PREVIEWS) {
                if (preview.level().getGameTime() % 4 == 0) {
                    preview.draw();
                }
            }
        });
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos bed = context.getClickedPos();
        BlockState state = context.getLevel().getBlockState(bed);
        if (!state.is(net.minecraft.tags.BlockTags.BEDS)) {
            return InteractionResult.PASS;
        }
        Player user = context.getPlayer();
        if (user == null || context.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(context.getLevel() instanceof ServerLevel level) || !(user instanceof ServerPlayer player)) {
            return InteractionResult.CONSUME;
        }
        UnsafeSleep.ShelterReport report = UnsafeSleep.inspect(level, bed);
        String hazard = UnsafeSleep.hazard(level, bed);
        boolean safe = report.safe() && hazard == null;
        int color = safe ? 0x12C965 : report.enclosed() ? 0xF2C230 : 0xE33A35;
        MutableComponent message = Component.empty();
        if (!report.enclosed()) {
            message = Component.translatable("granules.charter.open");
        }
        if (!report.built()) {
            message = append(message, Component.translatable("granules.charter.built"));
        }
        if (!report.lit()) {
            message = append(message, Component.translatable("granules.charter.light"));
        }
        if (hazard != null) {
            message = append(message, Component.translatable("granules.charter.hazard", Component.translatable("granules.sleep." + hazard)));
        }
        if (message.getString().isBlank()) {
            message = Component.translatable("granules.charter.safe");
        }
        player.sendOverlayMessage(message);
        PREVIEWS.add(new Preview(level, report.minimum(), report.maximum(), report.openings(), level.getGameTime() + 60, color));
        return InteractionResult.SUCCESS;
    }

    private static MutableComponent append(MutableComponent message, Component condition) {
        if (!message.getString().isBlank()) {
            message.append(Component.literal("; "));
        }
        message.append(condition);
        return message;
    }

    private record Preview(ServerLevel level, BlockPos low, BlockPos high, List<BlockPos> openings, long expiry, int color) {
        private void draw() {
            DustParticleOptions dust = new DustParticleOptions(color, 0.65F);
            int x0 = low.getX();
            int y0 = low.getY();
            int z0 = low.getZ();
            int x1 = high.getX() + 1;
            int y1 = high.getY() + 1;
            int z1 = high.getZ() + 1;
            edge(dust, x0, y0, z0, x1, y0, z0);
            edge(dust, x0, y0, z1, x1, y0, z1);
            edge(dust, x0, y1, z0, x1, y1, z0);
            edge(dust, x0, y1, z1, x1, y1, z1);
            edge(dust, x0, y0, z0, x0, y1, z0);
            edge(dust, x1, y0, z0, x1, y1, z0);
            edge(dust, x0, y0, z1, x0, y1, z1);
            edge(dust, x1, y0, z1, x1, y1, z1);
            edge(dust, x0, y0, z0, x0, y0, z1);
            edge(dust, x1, y0, z0, x1, y0, z1);
            edge(dust, x0, y1, z0, x0, y1, z1);
            edge(dust, x1, y1, z0, x1, y1, z1);
            DustParticleOptions openingDust = new DustParticleOptions(0xEF3030, 1.0F);
            for (BlockPos opening : openings) {
                int openingX = opening.getX();
                int openingY = opening.getY();
                int openingZ = opening.getZ();
                edge(openingDust, openingX, openingY, openingZ, openingX + 1, openingY, openingZ);
                edge(openingDust, openingX, openingY, openingZ + 1, openingX + 1, openingY, openingZ + 1);
                edge(openingDust, openingX, openingY + 1, openingZ, openingX + 1, openingY + 1, openingZ);
                edge(openingDust, openingX, openingY + 1, openingZ + 1, openingX + 1, openingY + 1, openingZ + 1);
                edge(openingDust, openingX, openingY, openingZ, openingX, openingY + 1, openingZ);
                edge(openingDust, openingX + 1, openingY, openingZ, openingX + 1, openingY + 1, openingZ);
                edge(openingDust, openingX, openingY, openingZ + 1, openingX, openingY + 1, openingZ + 1);
                edge(openingDust, openingX + 1, openingY, openingZ + 1, openingX + 1, openingY + 1, openingZ + 1);
            }
        }

        private void edge(DustParticleOptions dust, int x0, int y0, int z0, int x1, int y1, int z1) {
            int steps = Math.max(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)), Math.abs(z1 - z0)) * 2;
            for (int step = 0; step <= steps; step++) {
                double fraction = steps == 0 ? 0 : (double) step / steps;
                point(dust, x0 + (x1 - x0) * fraction, y0 + (y1 - y0) * fraction, z0 + (z1 - z0) * fraction);
            }
        }

        private void point(DustParticleOptions dust, double x, double y, double z) {
            level.sendParticles(dust, x, y, z, 1, 0, 0, 0, 0);
        }
    }
}
