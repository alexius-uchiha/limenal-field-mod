package dev.alexiusuchiha.limenalfield;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LimenalFieldMod implements ModInitializer {
    public static final String MOD_ID = "limenal_field";
    public static final ResourceKey<Level> FIELD_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            Identifier.fromNamespaceAndPath(MOD_ID, "field")
    );
    private static final Map<UUID, ReturnPoint> RETURN_POINTS = new ConcurrentHashMap<>();

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(
                        net.minecraft.commands.Commands.literal("limenalfield_toggle")
                                .executes(context -> toggle(context.getSource().getPlayerOrException()))
                )
        );
    }

    private static int toggle(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        ServerLevel current = player.level();
        boolean enteringField = !current.dimension().equals(FIELD_DIMENSION);

        if (enteringField) {
            ServerLevel destination = server.getLevel(FIELD_DIMENSION);
            if (destination == null) {
                player.sendSystemMessage(Component.literal("Die Felddimension konnte nicht geladen werden."));
                return 0;
            }

            RETURN_POINTS.put(
                    player.getUUID(),
                    new ReturnPoint(current.dimension(), player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot())
            );
            FieldBuilder.buildIfNeeded(destination);
            BlockPos landing = destination.getHeightmapPos(
                    Heightmap.Types.WORLD_SURFACE,
                    new BlockPos(0, destination.getMinY(), -6)
            );
            player.teleportTo(
                    destination,
                    landing.getX() + 0.5,
                    landing.getY() + 0.1,
                    landing.getZ() + 0.5,
                    Set.of(),
                    player.getYRot(),
                    player.getXRot(),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }

        ReturnPoint previous = RETURN_POINTS.remove(player.getUUID());
        if (previous != null) {
            ServerLevel returnLevel = server.getLevel(previous.dimension());
            if (returnLevel != null) {
                player.teleportTo(
                        returnLevel,
                        previous.x(),
                        previous.y(),
                        previous.z(),
                        Set.of(),
                        previous.yaw(),
                        previous.pitch(),
                        true
                );
                return Command.SINGLE_SUCCESS;
            }
        }

        ServerLevel overworld = server.overworld();
        BlockPos fallback = overworld.getHeightmapPos(
                Heightmap.Types.WORLD_SURFACE,
                new BlockPos(0, overworld.getMinY(), 0)
        );
        player.teleportTo(
                overworld,
                fallback.getX() + 0.5,
                fallback.getY() + 0.1,
                fallback.getZ() + 0.5,
                Set.of(),
                player.getYRot(),
                player.getXRot(),
                true
        );
        return Command.SINGLE_SUCCESS;
    }

    private record ReturnPoint(ResourceKey<Level> dimension, double x, double y, double z, float yaw, float pitch) {
    }
}
