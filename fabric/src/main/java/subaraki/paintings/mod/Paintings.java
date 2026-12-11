package subaraki.paintings.mod;

import net.fabricmc.api.ModInitializer;
import subaraki.paintings.Constants;
import subaraki.paintings.events.Events;
import subaraki.paintings.network.FabricNetwork;

public class Paintings implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricNetwork.registerPackets();
        FabricNetwork.registerServer();
        Events.register();
        Constants.registerConfig();
    }
}
