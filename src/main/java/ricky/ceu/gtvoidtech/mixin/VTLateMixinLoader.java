package ricky.ceu.gtvoidtech.mixin;

import java.util.ArrayList;
import java.util.List;

import net.minecraftforge.fml.common.Loader;

import zone.rong.mixinbooter.ILateMixinLoader;

public class VTLateMixinLoader implements ILateMixinLoader {
    /*
     * @Override
     * public List<String> getMixinConfigs() {
     * return Collections.singletonList("gtvoidtech.mixins.json");
     * }
     * 
     */

    @Override
    public List<String> getMixinConfigs() {
        List<String> configs = new ArrayList<>();
        configs.add("gtvoidtech.mixins.json");

        if (Loader.isModLoaded("zbgt")) {
            configs.add("gtvoidtech.zbgt.mixins.json");
        }
        return configs;
    }
}
