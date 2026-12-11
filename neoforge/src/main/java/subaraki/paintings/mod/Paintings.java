package subaraki.paintings.mod;


import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import subaraki.paintings.Constants;
import subaraki.paintings.network.NetworkHandler;

@Mod(Constants.MODID)
public class Paintings {

    public Paintings(ModContainer ctx) {
        NetworkHandler.sendServerpacket = ClientPacketDistributor::sendToServer;
        Constants.registerConfig();
    }
}
