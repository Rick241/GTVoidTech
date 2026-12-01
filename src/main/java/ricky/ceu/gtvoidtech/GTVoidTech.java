package ricky.ceu.gtvoidtech;

import appeng.api.AEApi;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import gregtech.GTInternalTags;

import ricky.ceu.gtvoidtech.api.util.GTVTLog;
import ricky.ceu.gtvoidtech.common.CommonProxy;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import ricky.ceu.gtvoidtech.common.parts.PartPatternTerminal;

import java.io.IOException;

@Mod(modid = GTVoidTech.MODID,
     name = GTVoidTech.NAME,
     version = GTVoidTech.VERSION,
     dependencies = GTInternalTags.DEP_VERSION_STRING)

public class GTVoidTech {

    public static final String MODID = Tags.MODID;
    public static final String NAME = Tags.MODNAME;
    public static final String VERSION = Tags.VERSION;

    @SidedProxy(modId = MODID,
                clientSide = "ricky.ceu.gtvoidtech.client.ClientProxy",
                serverSide = "ricky.ceu.gtvoidtech.common.CommonProxy")
    public static CommonProxy proxy;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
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
}
