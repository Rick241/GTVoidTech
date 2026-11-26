package ricky.ceu.gtvoidtech.common.metatileentities.multi.multiblockpart;

import gregtech.api.gui.widgets.*;

/*
 * public class MTEPressureHatch extends MetaTileEntityMultiblockNotifiablePart implements
 * IMultiblockAbilityPart<IFluidTank> {
 * 
 * private int IPressureTank;
 * private final int localPressureTank = IPressureTank;
 * private int slotLimit = Integer.MAX_VALUE;
 * 
 * public MTEPressureHatch(ResourceLocation metaTileEntityId, int tier, boolean isExportHatch) {
 * super(metaTileEntityId, tier, isExportHatch);
 * this.fluidTank = new localPressureTank(this, isExportHatch, () -> slotLimit);
 * initializeInventory();
 * }
 * 
 * 
 * @Override
 * public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
 * return new MTEPressureHatch(metaTileEntityId, isExportHatch);
 * }
 * 
 * @Override
 * protected boolean openGUIOnRightClick() {
 * return !isExportHatch;
 * }
 * 
 * @Override
 * protected ModularUI createUI(EntityPlayer entityPlayer) {
 * ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 176, 166 + 20);
 * 
 * PhantomFluidWidget tankWidget = new PhantomFluidWidget(69, 52, 18, 18, this.fluidTank::getFluid,
 * this.fluidTank::setFluid).showTip(false).setBackgroundTexture(null);
 * 
 * builder.image(7, 16, 81, 55, GuiTextures.DISPLAY)
 * .widget(new ImageWidget(91, 36, 14, 15, GuiTextures.TANK_ICON))
 * .widget(new SlotWidget(exportItems, 0, 90, 53, true, false)
 * .setBackgroundTexture(GuiTextures.SLOT, GuiTextures.OUT_SLOT_OVERLAY));
 * 
 * final int textYPos = 80;
 * builder.widget(new ImageWidget(7, textYPos, 18 * 4, 20, GuiTextures.DISPLAY)
 * .setTooltip("zbgt.machine.super_input_bus.slot_limit"));
 * builder.widget(new TextFieldWidget2(9, textYPos + 5, 18 * 4, 16,
 * () -> String.valueOf(this.slotLimit),
 * (string) -> {
 * if (!string.isEmpty()) {
 * this.slotLimit = Integer.parseInt(string);
 * }
 * this.fluidTank.onContentsChangedButPublic();
 * }).setMaxLength(10).setNumbersOnly(1, Integer.MAX_VALUE));
 * 
 * return builder.label(6, 6, getMetaFullName())
 * .widget(new SimpleTextWidget(11, 20, "", 0xFFFFFF, getFluidNameText(this.fluidTank)).setCenter(false))
 * .widget(tankWidget)
 * .widget(new FluidContainerSlotWidget(importItems, 0, 90, 16, false)
 * .setBackgroundTexture(GuiTextures.SLOT, GuiTextures.IN_SLOT_OVERLAY))
 * .bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 20)
 * .build(getHolder(), entityPlayer);
 * }
 * private Supplier<String> getFluidNameText(localPressureTank fluidTank) {
 * return () -> fluidTank.getFluid() != null ? fluidTank.getFluid().getLocalizedName() : "";
 * }
 * 
 * @Override
 * public MultiblockAbility<IFluidTank> getAbility() {
 * return MultiblockAbility.IMPORT_FLUIDS;
 * }
 * 
 * @Override
 * public void registerAbilities(List<IFluidTank> abilityList) {
 * abilityList.add(fluidTank);
 * }
 * 
 * @Override
 * public void update() {
 * super.update();
 * if (!getWorld().isRemote && !isExportHatch) {
 * fillContainerFromInternalTank(fluidTank);
 * }
 * }
 * 
 * @SideOnly(Side.CLIENT)
 * 
 * @Override
 * public void renderMetaTileEntity(CCRenderState renderState, @NotNull Matrix4 translation,
 * IVertexOperation[] pipeline) {
 * super.renderMetaTileEntity(renderState, translation, pipeline);
 * if (shouldRenderOverlay()) {
 * Textures.FLUID_HATCH_INPUT_OVERLAY.renderSided(getFrontFacing(), renderState, translation, pipeline);
 * VTTextures.PRESSURE_HATCH_MP.renderSided(getFrontFacing(), renderState, translation, pipeline);
 * }
 * }
 * 
 * }
 */
