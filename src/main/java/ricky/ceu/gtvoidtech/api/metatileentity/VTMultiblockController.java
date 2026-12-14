package ricky.ceu.gtvoidtech.api.metatileentity;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import org.jetbrains.annotations.NotNull;

import gregtech.api.GTValues;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.Widget;
import gregtech.api.gui.widgets.AdvancedTextWidget;
import gregtech.api.gui.widgets.IndicatorImageWidget;
import gregtech.api.gui.widgets.ScrollableListWidget;
import gregtech.api.gui.widgets.ToggleButtonWidget;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.recipeproperties.IRecipePropertyStorage;

import gregicality.multiblocks.api.capability.impl.GCYMMultiblockRecipeLogic;
import gregicality.multiblocks.api.metatileentity.GCYMRecipeMapMultiblockController;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;

public abstract class VTMultiblockController extends GCYMRecipeMapMultiblockController {

    // Тиры всех 8 компонентных блоков (0 = отсутствует в структуре, 1..8 = LV..UV)
    protected int motorTier = 0;
    protected int pistonTier = 0;
    protected int pumpTier = 0;
    protected int conveyorTier = 0;
    protected int robotArmTier = 0;
    protected int emitterTier = 0;
    protected int sensorTier = 0;
    protected int fieldGenTier = 0;

    public VTMultiblockController(ResourceLocation metaTileEntityId, RecipeMap<?>... recipeMaps) {
        super(metaTileEntityId, recipeMaps);
        this.recipeMapWorkable = new VTMultiblockRecipeLogic(this);
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.motorTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.MOTOR_TIER_KEY, 0);
        this.pistonTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.PISTON_TIER_KEY, 0);
        this.pumpTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.PUMP_TIER_KEY, 0);
        this.conveyorTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.CONVEYOR_TIER_KEY, 0);
        this.robotArmTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.ROBOT_ARM_TIER_KEY, 0);
        this.emitterTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.EMITTER_TIER_KEY, 0);
        this.sensorTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.SENSOR_TIER_KEY, 0);
        this.fieldGenTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.FIELD_GEN_TIER_KEY, 0);
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.motorTier = 0;
        this.pistonTier = 0;
        this.pumpTier = 0;
        this.conveyorTier = 0;
        this.robotArmTier = 0;
        this.emitterTier = 0;
        this.sensorTier = 0;
        this.fieldGenTier = 0;
    }

    @Override
    public void setRecipeMapIndex(int index) {
        if (getWorld() != null && !getWorld().isRemote && getRecipeMapIndex() != index) {
            if (this.recipeMapWorkable != null) {
                this.recipeMapWorkable.invalidate();
            }
        }
        super.setRecipeMapIndex(index);
    }

    @Override
    protected ModularUI.Builder createUITemplate(EntityPlayer entityPlayer) {
        int width = 216;
        int height = 208;

        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, width, height);

        builder.image(4, 4, width - 8, 109, GuiTextures.DISPLAY);

        builder.widget(new IndicatorImageWidget(width - 24, 93, 17, 17, getLogo())
                .setWarningStatus(getWarningLogo(), this::addWarningText)
                .setErrorStatus(getErrorLogo(), this::addErrorText));

        ScrollableListWidget scrollList = new ScrollableListWidget(8, 8, width - 32, 101);
        scrollList.addWidget(new AdvancedTextWidget(0, 0, this::addDisplayText, 0xFFFFFF)
                .setMaxWidthLimit(width - 36)
                .setClickHandler(this::handleDisplayClick));
        builder.widget(scrollList);

        builder.widget(new ToggleButtonWidget(width - 25, 72, 18, 18,
                GuiTextures.BUTTON_POWER, this.recipeMapWorkable::isWorkingEnabled,
                this.recipeMapWorkable::setWorkingEnabled));

        Widget flexButton = getFlexButton(width - 25, 50, 18, 18);
        if (flexButton != null) {
            builder.widget(flexButton);
        }

        builder.bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 27, 125);

        return builder;
    }

    /**
     * Общий множитель длительности рецепта от всех установленных компонентов
     */
    public double getDurationMultiplier() {
        double mult = 1.0;
        if (motorTier > 0) mult *= Math.pow(0.90, motorTier);
        if (pistonTier > 0) mult *= Math.pow(1.08, pistonTier);
        if (pumpTier > 0) mult *= Math.pow(0.90, pumpTier);
        if (robotArmTier > 0) mult *= Math.pow(0.90, robotArmTier);
        if (emitterTier > 0) mult *= Math.pow(1.05, emitterTier);
        if (sensorTier > 0) mult *= Math.pow(0.95, sensorTier);
        return mult;
    }

    /**
     * Общий множитель энергопотребления (EU/t) от всех установленных компонентов
     */
    public double getEnergyMultiplier() {
        double mult = 1.0;
        if (motorTier > 0) mult *= Math.pow(1.05, motorTier);
        if (pumpTier > 0) mult *= Math.pow(1.06, pumpTier);
        if (conveyorTier > 0) mult *= Math.pow(1.05, conveyorTier);
        if (robotArmTier > 0) mult *= Math.pow(1.10, robotArmTier);
        if (emitterTier > 0) mult *= Math.pow(0.93, emitterTier);
        if (sensorTier > 0) mult *= Math.pow(0.96, sensorTier);
        if (fieldGenTier > 0) mult *= Math.pow(0.92, fieldGenTier);
        return mult;
    }

    /**
     * Расчёт максимального числа параллельных рецептов от компонентов
     */
    @Override
    public int getMaxParallel() {
        int parallel = super.getMaxParallel();
        int bonusParallel = 0;

        if (pistonTier > 0) bonusParallel += pistonTier * 2; // Default * 2
        if (conveyorTier > 0) bonusParallel += conveyorTier * 2;// Default * 2
        if (robotArmTier > 0) bonusParallel += robotArmTier; // Default * 2

        if (bonusParallel > 0) {
            parallel = Math.max(parallel, 1) + bonusParallel;
        }
        if (sensorTier > 0 && parallel > 1) {
            parallel = Math.max(1, (int) Math.floor(parallel * 0.75));
        }
        return parallel;
    }

    @Override
    public boolean isParallel() {
        return pistonTier > 0 || conveyorTier > 0 || robotArmTier > 0 || super.isParallel();
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        addComponentLine(textList, "gtvoidtech.gui.comp.motor", motorTier);
        addComponentLine(textList, "gtvoidtech.gui.comp.piston", pistonTier);
        addComponentLine(textList, "gtvoidtech.gui.comp.pump", pumpTier);
        addComponentLine(textList, "gtvoidtech.gui.comp.conveyor", conveyorTier);
        addComponentLine(textList, "gtvoidtech.gui.comp.robot_arm", robotArmTier);
        addComponentLine(textList, "gtvoidtech.gui.comp.emitter", emitterTier);
        addComponentLine(textList, "gtvoidtech.gui.comp.sensor", sensorTier);
        addComponentLine(textList, "gtvoidtech.gui.comp.field_gen", fieldGenTier);

        if (hasAnyComponent()) {
            int durPct = (int) Math.round((getDurationMultiplier() - 1.0) * 100);
            int euPct = (int) Math.round((getEnergyMultiplier() - 1.0) * 100);

            String durStr = (durPct <= 0 ? TextFormatting.GREEN : TextFormatting.RED) + (durPct > 0 ? "+" : "") +
                    durPct + "%";
            String euStr = (euPct <= 0 ? TextFormatting.GREEN : TextFormatting.RED) + (euPct > 0 ? "+" : "") + euPct +
                    "%";

            textList.add(new TextComponentString(
                    TextFormatting.GRAY + I18n.format("gtvoidtech.gui.comp.summary", durStr, euStr)));
        }
    }

    private void addComponentLine(List<ITextComponent> textList, String langKey, int tier) {
        if (tier > 0) {
            textList.add(new TextComponentString(
                    TextFormatting.GRAY + I18n.format(langKey) + ": " + GTValues.VNF[tier]));
        }
    }

    private boolean hasAnyComponent() {
        return motorTier > 0 || pistonTier > 0 || pumpTier > 0 || conveyorTier > 0 || robotArmTier > 0 ||
                emitterTier > 0 || sensorTier > 0 || fieldGenTier > 0;
    }

    /**
     * Единая логика обработки рецептов для всех многоблоков VT
     */
    protected static class VTMultiblockRecipeLogic extends GCYMMultiblockRecipeLogic {

        private final VTMultiblockController vtController;

        public VTMultiblockRecipeLogic(VTMultiblockController controller) {
            super(controller);
            this.vtController = controller;
        }

        @Override
        protected void modifyOverclockPost(@NotNull int[] resultOverclock, @NotNull IRecipePropertyStorage storage) {
            super.modifyOverclockPost(resultOverclock, storage);
            // resultOverclock[0] = итоговый EUt, resultOverclock[1] = итоговая длительность (в тиках)
            resultOverclock[0] = Math.max(1, (int) Math.round(resultOverclock[0] * vtController.getEnergyMultiplier()));
            resultOverclock[1] = Math.max(1,
                    (int) Math.round(resultOverclock[1] * vtController.getDurationMultiplier()));
        }
    }
}
