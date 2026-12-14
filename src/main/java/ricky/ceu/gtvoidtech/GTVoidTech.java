package ricky.ceu.gtvoidtech;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import gregtech.GTInternalTags;
import gregtech.common.ConfigHolder;

import appeng.api.AEApi;
import ricky.ceu.gtvoidtech.api.util.GTVTLog;
import ricky.ceu.gtvoidtech.common.CommonProxy;
import ricky.ceu.gtvoidtech.common.parts.PartPatternTerminal;

@Mod(modid = GTVoidTech.MODID,
        name = GTVoidTech.NAME,
        version = GTVoidTech.VERSION,
        dependencies = GTInternalTags.DEP_VERSION_STRING + "after:zbgt")
public class GTVoidTech {

    public static final String MODID = Tags.MODID;
    public static final String NAME = Tags.MODNAME;
    public static final String VERSION = Tags.VERSION;

    @SidedProxy(modId = MODID,
            clientSide = "ricky.ceu.gtvoidtech.client.ClientProxy",
            serverSide = "ricky.ceu.gtvoidtech.common.CommonProxy")
    public static CommonProxy proxy;

    @EventHandler
    public void onConstruction(FMLConstructionEvent event) {
        enableHighTierContentInConfig();
        ConfigHolder.machines.highTierContent = true;
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ConfigHolder.machines.highTierContent = true;
        MinecraftForge.EVENT_BUS.register(this);
        GTVTLog.init(event.getModLog());

        proxy.preInit();

        // Register models for the custom Pattern Terminal part
        AEApi.instance().registries().partModels()
                .registerModels(PartPatternTerminal.MODEL_OFF, PartPatternTerminal.MODEL_ON);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) throws IOException {
        proxy.postInit();
    }

    @Mod.Instance(MODID)
    public static GTVoidTech instance;

    private static void enableHighTierContentInConfig() {
        File configDir = Loader.instance().getConfigDir();
        Path gtConfig = new File(configDir, "gregtech/gregtech.cfg").toPath();
        if (Files.exists(gtConfig)) {
            try {
                String content = new String(Files.readAllBytes(gtConfig), StandardCharsets.UTF_8);
                if (content.contains("B:highTierContent=false")) {
                    content = content.replace("B:highTierContent=false", "B:highTierContent=true");
                    Files.write(gtConfig, content.getBytes(StandardCharsets.UTF_8));
                }
            } catch (IOException ignored) {
            }
        }
    }
}
