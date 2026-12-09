package subaraki.paintings.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class FabricNetwork {

    public static void registerPackets() {
        PayloadTypeRegistry.clientboundPlay().register(NetworkHandler.CPACKETSCREEN_TYPE, NetworkHandler.CPACKETSCREEN_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(NetworkHandler.CPACKETSYNC_TYPE, NetworkHandler.CPACKETSYNC_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(NetworkHandler.SPACKETPAINTING_TYPE, NetworkHandler.SPACKETPAINTING_CODEC);
    }

    public static void registerServer() {
        ServerNetwork.registerPayloadHandler();
    }

    public static void registerClient() {
        ClientNetwork.registerPayloadHandler();
    }
}
