package subaraki.paintings.conf;

import com.teamresourceful.resourcefulconfig.api.annotations.*;
import subaraki.paintings.Constants;

@com.teamresourceful.resourcefulconfig.api.annotations.Config(Constants.MODID)
@ConfigInfo(titleTranslation = "text.config.paintings.title")
public class Config {
    @ConfigEntry(id = "use_vanilla_only", translation = "text.config.paintings.option.use_vanilla_only")
    public static boolean VANILLA_ONLY = false;

    @ConfigEntry(id = "use_selection_gui", translation = "text.config.paintings.option.use_selection_gui")
    public static boolean USE_UI = true;

    @ConfigEntry(id = "cycle_paintings", translation = "text.config.paintings.option.cycle_paintings")
    public static boolean CAN_CYCLE = false;

    @ConfigEntry(id = "show_painting_size", translation = "text.config.paintings.option.show_painting_size")
    public static boolean SHOW_SIZES = true;

}
