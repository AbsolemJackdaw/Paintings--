package subaraki.paintings;

import com.teamresourceful.resourcefulconfig.api.loader.Configurator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import subaraki.paintings.conf.Config;
import subaraki.paintings.utils.PaintingUtility;

public class Constants {

    public static final String MODID = "paintings";
    public static final Logger LOGGER = LogManager.getLogger(MODID);
    public static final PaintingUtility UTILITY = new PaintingUtility();
    public static final Configurator CONFIG = new Configurator(MODID);

    public static void registerConfig() {
        CONFIG.register(Config.class);
    }
}
