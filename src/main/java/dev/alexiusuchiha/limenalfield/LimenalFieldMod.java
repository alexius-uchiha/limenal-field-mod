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

import java.util.Set;

public final class LimenalFieldMod implements ModInitializer {
    public static final String MOD_ID = "limenal_field";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
    public static final ResourceKey<Level> FIELD_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            Identifier.fromNamespaceAndPath(MOD_ID, "field")
    );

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
        if (server == null) {
            return 0;
        }

        ServerLevel destination;
        boolean enteringField = !player.level().dimension().equals(FIELD_DIMENSION);
        if (enteringField) {
            destination = server.getLevel(FIELD_DIMENSION);
            if (destination == null) {
                player.sendSystemMessage(Component.literal("Die Felddimension konnte nicht geladen werden."));
                return 0;
            }
            FieldBuilder.buildIfNeeded(destination);
        } else {
            destination = server.overworld();
        }

        BlockPos landing;
        if (enteringField) {
            landing = new BlockPos(
                    0,
                    destination.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(0, destination.getMinY(), -6)).getY(),
                    -6
            );
        } else {
            landing = destination.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(0, destination.getMinY(), 0));
        }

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
}
