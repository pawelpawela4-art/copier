package com.example.copier;

import com.example.copier.block.CopierBlockEntity;
import com.example.copier.network.OpenCopierPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CopierMod implements ModInitializer {
    public static final String MOD_ID = "copier";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Maksymalny kwadrat dystansu gracza od kopiarki, przy którym GUI może się otworzyć (8 bloków). */
    private static final double MAX_OPEN_DISTANCE_SQ = 64.0;

    @Override
    public void onInitialize() {
        ModRegistry.register();

        PayloadTypeRegistry.playC2S().register(OpenCopierPayload.ID, OpenCopierPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(OpenCopierPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            BlockPos pos = payload.pos();

            context.server().execute(() -> {
                World world = player.getWorld();

                if (player.squaredDistanceTo(Vec3d.ofCenter(pos)) > MAX_OPEN_DISTANCE_SQ) {
                    LOGGER.debug("Gracz {} zbyt daleko od kopiarki {}", player.getName().getString(), pos);
                    return;
                }

                if (world.getBlockEntity(pos) instanceof CopierBlockEntity be) {
                    player.openHandledScreen(be);
                } else {
                    LOGGER.debug("Pod pozycją {} nie ma kopiarki", pos);
                }
            });
        });

        LOGGER.info("Copier mod załadowany");
    }
}