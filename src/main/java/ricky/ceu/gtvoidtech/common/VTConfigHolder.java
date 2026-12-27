package ricky.ceu.gtvoidtech.common;

import net.minecraftforge.common.config.Config;

import ricky.ceu.gtvoidtech.GTVoidTech;

@Config.LangKey(GTVoidTech.MODID + ".config." + GTVoidTech.MODID)

@Config(modid = GTVoidTech.MODID, name = GTVoidTech.MODID + "/" + GTVoidTech.MODID, category = "GTVoidTech")

public class VTConfigHolder {

    @Config.Name("General Options")
    @Config.RequiresMcRestart
    public static final General general = new General();

    @Config.Name("Steam Advanced Furnace max value of Parallel")
    @Config.RequiresMcRestart
    @Config.Comment("Configs for GT:VoidTech steam machines")
    public static final SteamMachines steamMachines = new SteamMachines();

    @Config.Name("Start IDs")
    @Config.Comment("Start IDs for meta items, machines and materials. Change if there are conflicts with other mods.")
    @Config.RequiresMcRestart
    public static final StartIDs startIDs = new StartIDs();

    public static class StartIDs {

        @Config.Comment({ "Start ID for custom meta items",
                "Default: 25000" })
        @Config.RangeInt(min = 0)
        public int metaItemCustomId = 15000;

        @Config.Comment({ "Start ID for custom meta machines (MTE)",
                "Default: 25500" })
        @Config.RangeInt(min = 0, max = 30000)
        public int metaMachineId = 19000;

        @Config.Comment({ "Start ID for custom materials",
                "Default: 9000" })
        @Config.RangeInt(min = 0, max = 30000)
        public int customMaterialId = 12000;

        @Config.RangeInt(min = 0, max = 30000)
        public int uniqMaterialId = 13000;
    }

    public static class General {

    }

    public static class SteamMachines {

        @Config.Comment({ "Set a max parallel of Advanced Large Steam Oven", "Default: 8" })
        public int maxLargeAdvSteamOvenParallel = 8;

        @Config.Comment({ "Set a max parallel of Advanced Large Steam Grinder", "Default: 8" })
        public int maxLargeSteamGrinderParallel = 8;

        @Config.Comment({ "Set a max parallel of Large Bronze Steam Compressor", "Default: 8" })
        public int maxLargeSteamBronzeCompressorParallel = 8;

        @Config.Comment({ "Set a max parallel of Large Bronze Extractor", "Default: 8" })
        public int maxLargeSteamBronzeExtractorParallel = 8;
    }

    @Config.Comment("Настройки реактора Коллапсара и термоядерной аннигиляции")
    public static Collapsar collapsar = new Collapsar();

    public static class Collapsar {
        @Config.Comment("Радиус термоядерной аннигиляции в чанках (сфера). 256 = 4096 блоков.")
        @Config.RangeInt(min = 4, max = 512)
        public int blastChunkRadius = 256;

        @Config.Comment("Миллисекунды серверного времени за тик на зачистку взрыва. " +
                "Выше = быстрее стирание, сильнее нагрузка на TPS. 12 мс безопасно для 20 TPS.")
        @Config.RangeDouble(min = 1.0, max = 45.0)
        public double blastBudgetMsPerTick = 12.0;
    }

}
