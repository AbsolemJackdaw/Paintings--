package subaraki.paintings.event;

import com.google.common.graph.Network;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import subaraki.paintings.Constants;
import subaraki.paintings.network.client.CPacketPaintingScreen;
import subaraki.paintings.network.client.CPacketPaintingUpdate;

@EventBusSubscriber(modid = Constants.MODID)
public class PaintingInteractEvent {

    @SubscribeEvent
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel() instanceof ServerLevel level)
            ProcessInteractionEvent.processInteractPainting(event.getEntity(), event.getTarget(), event.getHand(), (painting, player) -> {
                var packet = new CPacketPaintingUpdate(painting.getVariant().value(), painting.getId());
                PacketDistributor.sendToPlayer(player, packet);
            });
    }
}
