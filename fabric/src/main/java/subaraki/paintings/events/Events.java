package subaraki.paintings.events;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.painting.Painting;
import subaraki.paintings.Constants;
import subaraki.paintings.event.ProcessInteractionEvent;
import subaraki.paintings.event.ProcessPlacementEvent;
import subaraki.paintings.network.client.CPacketPaintingScreen;
import subaraki.paintings.network.client.CPacketPaintingUpdate;
import subaraki.paintings.network.supplier.PlacementPacketSupplier;
import subaraki.paintings.network.supplier.SyncpacketSupplier;

public class Events {

    public static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, target, hitResult) -> {
            SyncpacketSupplier packetSupplier = (painting, serverPlayer) -> {
                var packet = new CPacketPaintingUpdate(painting.getVariant().value(), painting.getId());
                //send to self
                ServerPlayNetworking.send(serverPlayer, packet);
                for (ServerPlayer tracking : PlayerLookup.tracking(serverPlayer)) {
                    //send to tracking
                    ServerPlayNetworking.send(tracking, packet);
                }
            };
            return ProcessInteractionEvent.processInteractPainting(player, target, hand, packetSupplier) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        });


        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof Painting painting) {
                Constants.UTILITY.updatePaintingBoundingBox(painting);
            }
        });


        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide()) {
                PlacementPacketSupplier preparePacket = (serverPlayer, painting, paintings) -> {
                    ServerPlayNetworking.send(serverPlayer, new CPacketPaintingScreen(paintings, hitResult.getBlockPos(), hitResult.getDirection()));
                };
                return ProcessPlacementEvent.processPlacementEvent(player.getItemInHand(hand), player, hitResult.getDirection(), hitResult.getBlockPos(), world, preparePacket) ?
                        InteractionResult.SUCCESS : InteractionResult.PASS;
            } else
                return InteractionResult.PASS;

        });
    }
}
