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

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import gregtech.GTInternalTags;
import gregtech.common.ConfigHolder;

import appeng.api.AEApi;
import ricky.ceu.gtvoidtech.api.util.GTVTLog;
import ricky.ceu.gtvoidtech.common.CommonProxy;
import ricky.ceu.gtvoidtech.common.parts.PartPatternTerminal;

@Mod(modid = GTVoidTech.MODID,
     name = GTVoidTech.NAME,
     version = GTVoidTech.VERSION,
     dependencies = GTInternalTags.DEP_VERSION_STRING)
public class GTVoidTech {

    public static final String MODID = Tags.MODID;
    public static final String NAME = Tags.MODNAME;
    public static final String VERSION = Tags.VERSION;

    private static final Logger LOG = LogManager.getLogger(GTVoidTech.MODID);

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
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit();
    }

    @Mod.Instance(MODID)
    public static GTVoidTech instance;

    private static void enableHighTierContentInConfig() {
        // Опционально: гейт через свой конфиг, чтобы не трогать чужой файл без спроса
        // if (!VTConfigHolder.patchGregTechConfig) return;

        Path gtConfig = new File(Loader.instance().getConfigDir(), "gregtech/gregtech.cfg").toPath();
        if (!Files.exists(gtConfig)) {
            // GT ещё не создал конфиг — править нечего, полагаемся на in-memory флаг
            return;
        }

        try {
            String content = new String(Files.readAllBytes(gtConfig), StandardCharsets.UTF_8);
            // Толерантно к пробелам, только эта строка, остальное (комментарии) не трогаем
            String updated = content.replaceAll(
                    "(?m)^(\\s*B:highTierContent\\s*=\\s*)false(\\s*)$", "$1true$2");

            if (!updated.equals(content)) {
                Files.write(gtConfig, updated.getBytes(StandardCharsets.UTF_8));
                LOG.info("[GTVoidTech] Enabled gregtech highTierContent (required for UHV+).");
            }
        } catch (IOException e) {
            LOG.error("[GTVoidTech] Could not patch gregtech.cfg; UHV+ content may be disabled.", e);
        }
    }
}
