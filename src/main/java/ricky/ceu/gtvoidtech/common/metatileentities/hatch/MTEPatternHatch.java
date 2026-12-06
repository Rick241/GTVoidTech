package ricky.ceu.gtvoidtech.common.metatileentities.hatch;

import static appeng.fluids.helper.DualityFluidInterface.TANK_CAPACITY;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.GregtechDataCodes;
import gregtech.api.capability.impl.*;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.GhostCircuitSlotWidget;
import gregtech.api.gui.widgets.ImageWidget;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.gui.widgets.TankWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import gregtech.api.recipes.ingredients.IntCircuitIngredient;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.metatileentities.multi.multiblockpart.appeng.MetaTileEntityAEHostablePart;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.crafting.ICraftingProviderHelper;
import appeng.api.networking.events.MENetworkCraftingPatternChange;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.items.misc.ItemEncodedPattern;
import appeng.me.GridAccessException;
import appeng.me.helpers.AENetworkProxy;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;

public class MTEPatternHatch extends MetaTileEntityAEHostablePart<IAEItemStack>
                             implements IMultiblockAbilityPart<IItemHandlerModifiable>, ICraftingProvider {

    public static final int PATTERN_SLOTS = 16;
    public static final int INPUT_BUFFER_SLOTS = 16;
    public static final int FLUID_TANKS = 4;
    public static final int TANK_CAPACITY = 16000;

    private boolean workingEnabled = true;
    private boolean wasOnline = false;
    private boolean patternsDirty = true;

    private FluidTankList fluidBuffer;

    public FluidTankList getFluidBuffer() {
        return this.fluidBuffer;
    }

    private final ItemStackHandler patternInventory = new ItemStackHandler(PATTERN_SLOTS) {

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
            syncCircuitFromPattern(slot);
            notifyPatternChange();
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof ItemEncodedPattern;
        }
    };

    private void syncCircuitFromPattern(int slot) {
        if (getWorld() == null || getWorld().isRemote || circuitInventory == null) return;
        ItemStack patternStack = patternInventory.getStackInSlot(slot);
        if (patternStack.isEmpty() || !(patternStack.getItem() instanceof ItemEncodedPattern)) return;

        ICraftingPatternDetails details = ((ItemEncodedPattern) patternStack.getItem()).getPatternForItem(patternStack,
                getWorld());
        if (details == null) return;

        for (IAEItemStack input : details.getCondensedInputs()) {
            if (input != null) {
                ItemStack raw = input.createItemStack();
                if (IntCircuitIngredient.isIntegratedCircuit(raw)) {
                    int circuitNum = IntCircuitIngredient.getCircuitConfiguration(raw);
                    circuitInventory.setCircuitValue(circuitNum);
                    return;
                }
            }
        }
    }

    private NotifiableItemStackHandler inputBuffer;
    private GhostCircuitItemStackHandler circuitInventory;
    private ItemHandlerList combinedImportHandler;

    public MTEPatternHatch(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, GTValues.EV, false, IItemStorageChannel.class);
    }

    private void getCircuitSlotTooltip(SlotWidget widget) {
        String configString;
        if (circuitInventory == null || circuitInventory.getCircuitValue() == GhostCircuitItemStackHandler.NO_CONFIG) {
            configString = new TextComponentTranslation("gregtech.gui.configurator_slot.no_value").getFormattedText();
        } else {
            configString = String.valueOf(circuitInventory.getCircuitValue());
        }
        widget.setTooltipText("gregtech.gui.configurator_slot.tooltip", configString);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MTEPatternHatch(metaTileEntityId);
    }

    @Override
    protected void initializeInventory() {
        super.initializeInventory();
        this.inputBuffer = new NotifiableItemStackHandler(this, INPUT_BUFFER_SLOTS, this, false);
        this.circuitInventory = new GhostCircuitItemStackHandler(this);
        this.combinedImportHandler = new ItemHandlerList(Arrays.asList(this.inputBuffer, this.circuitInventory));

        NotifiableFluidTank[] tanks = new NotifiableFluidTank[FLUID_TANKS];
        for (int i = 0; i < FLUID_TANKS; i++) {
            tanks[i] = new NotifiableFluidTank(TANK_CAPACITY, this, false);
        }
        this.fluidBuffer = new FluidTankList(false, tanks);

        this.importItems = this.combinedImportHandler;
        this.itemInventory = this.combinedImportHandler;
        this.importFluids = this.fluidBuffer;
        this.fluidInventory = this.fluidBuffer;
    }

    @Override
    public MultiblockAbility<IItemHandlerModifiable> getAbility() {
        return MultiblockAbility.IMPORT_ITEMS;
    }

    @Override
    public void registerAbilities(List<IItemHandlerModifiable> abilityList) {
        abilityList.add(this.combinedImportHandler);
    }

    @Override
    public boolean canPartShare() {
        return true;
    }

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        if (!isOnline || getWorld() == null) return;
        for (int i = 0; i < patternInventory.getSlots(); i++) {
            ItemStack stack = patternInventory.getStackInSlot(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof ItemEncodedPattern)) continue;
            ItemEncodedPattern item = (ItemEncodedPattern) stack.getItem();
            ICraftingPatternDetails details = item.getPatternForItem(stack, getWorld());
            if (details != null) {
                helper.addCraftingOption(this, new CircuitStrippedPattern(details));
            }
        }
    }

    @Nullable
    private static FluidStack extractAEFluid(ItemStack stack) {
        if (stack.isEmpty()) return null;

        String regName = String.valueOf(stack.getItem().getRegistryName());
        boolean isPacketItem = regName.contains("fluid_drop") || regName.contains("fluid_packet") ||
                regName.contains("fluid_dummy");

        if (!isPacketItem) {
            return null;
        }

        // 1. Через стандартное IFluidHandlerItem capability (AE2UEL)
        IFluidHandlerItem fluidHandler = stack.getCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY,
                null);
        if (fluidHandler != null) {
            FluidStack drained = fluidHandler.drain(Integer.MAX_VALUE, false);
            if (drained != null && drained.amount > 0) {
                return drained;
            }
        }

        // 2. Через NBT (AE2FC / AE2FC Rework Unofficial)
        if (stack.hasTagCompound()) {
            NBTTagCompound tag = stack.getTagCompound();
            FluidStack fluid = FluidStack.loadFluidStackFromNBT(tag);

            if (fluid == null && tag.hasKey("FluidStack")) {
                fluid = FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("FluidStack"));
            }
            if (fluid == null && tag.hasKey("Fluid")) {
                fluid = FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("Fluid"));
            }
            if (fluid == null && tag.hasKey("fluid")) {
                fluid = FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("fluid"));
            }

            if (fluid != null) {
                // В ae2fc:fluid_drop объём в mB равен количеству предметов в стаке (stack.getCount())
                if (regName.contains("fluid_drop") || fluid.amount <= 0) {
                    fluid.amount = stack.getCount();
                }
                return fluid;
            } else {
                System.out.println("[GTVoidTech] Unknown AE2 fluid NBT format for " + regName + ": " + tag);
            }
        }

        return null;
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails patternDetails, InventoryCrafting table) {
        if (!isOnline) return false;

        // Если в обёрнутом шаблоне была интегральная схема — переключаем люк на её номер перед подачей ресурсов
        if (patternDetails instanceof CircuitStrippedPattern) {
            int circuit = ((CircuitStrippedPattern) patternDetails).circuitConfig;
            if (circuit >= 0 && circuitInventory != null && circuitInventory.getCircuitValue() != circuit) {
                circuitInventory.setCircuitValue(circuit);
            }
        }

        for (int i = 0; i < table.getSizeInventory(); i++) {
            ItemStack stack = table.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (IntCircuitIngredient.isIntegratedCircuit(stack)) continue;

            // 1. Проверяем, является ли предмет жидкостной каплей/пакетом AE2FC или AE2UEL
            FluidStack aeFluid = extractAEFluid(stack);
            if (aeFluid != null && aeFluid.amount > 0) {
                int filled = this.fluidBuffer.fill(aeFluid, true);
                if (filled < aeFluid.amount) {
                    return false; // В баках люка недостаточно места
                }
                continue;
            }

            // 2. Иначе вставляем как обычный предмет в inputBuffer
            ItemStack remaining = insertIntoHandler(inputBuffer, stack.copy());
            if (!remaining.isEmpty()) return false;
        }

        MultiblockControllerBase controller = getController();
        if (controller != null) {
            controller.getNotifiedItemInputList().add(this.combinedImportHandler);
            controller.getNotifiedFluidInputList().add(this.fluidBuffer);
        }
        return true;
    }

    @Override
    public boolean isBusy() {
        for (int i = 0; i < inputBuffer.getSlots(); i++) {
            if (!inputBuffer.getStackInSlot(i).isEmpty()) return true;
        }
        for (int i = 0; i < fluidBuffer.getTanks(); i++) {
            if (fluidBuffer.getTankAt(i).getFluidAmount() > 0) return true;
        }
        return false;
    }

    public void notifyPatternChange() {
        patternsDirty = true;
        if (getWorld() == null || getWorld().isRemote) return;
        AENetworkProxy proxy = getProxy();
        if (proxy == null) return;
        try {
            proxy.getGrid().postEvent(new MENetworkCraftingPatternChange(this, proxy.getNode()));
        } catch (GridAccessException ignored) {}
    }

    private static ItemStack insertIntoHandler(IItemHandlerModifiable handler, ItemStack stack) {
        for (int i = 0; i < handler.getSlots(); i++) {
            stack = handler.insertItem(i, stack, false);
            if (stack.isEmpty()) return ItemStack.EMPTY;
        }
        return stack;
    }

    @Override
    public void update() {
        super.update();
        if (getWorld() == null || getWorld().isRemote) return;

        if (this.isOnline != this.wasOnline) {
            this.wasOnline = this.isOnline;
            if (this.isOnline) {
                notifyPatternChange();
            }
        }

        if (patternsDirty) {
            patternsDirty = false;
            notifyPatternChange();
        }
        if (shouldSyncME()) updateMEStatus();
    }

    @Override
    public void gridChanged() {
        notifyPatternChange();
    }

    @NotNull
    @Override
    public AECableType getCableConnectionType(@NotNull AEPartLocation part) {
        if (part.getFacing() != this.getFrontFacing()) return AECableType.NONE;
        return AECableType.SMART;
    }

    @Override
    protected ModularUI createUI(EntityPlayer player) {
        // Размер окна 176x202, чтобы поместились две сетки 4x4 и инвентарь игрока
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 176, 224)
                .label(8, 6, getMetaFullName());

        builder.dynamicLabel(8, 16, () -> isOnline ? I18n.format("gregtech.gui.me_network.online") :
                I18n.format("gregtech.gui.me_network.offline"), 0x404040);

        // Левая сетка 4x4 (16 слотов для закодированных шаблонов AE2)
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                int idx = y * 4 + x;
                builder.widget(new SlotWidget(patternInventory, idx, 8 + x * 18, 30 + y * 18, true, true)
                        .setBackgroundTexture(GuiTextures.SLOT));
            }
        }

        // Центральная колонка: декоративная иконка стрелок сверху и слот интегральной схемы снизу (как на скриншоте)
        builder.widget(new ImageWidget(80, 48, 16, 16, GuiTextures.ARROW_DOUBLE));

        GhostCircuitSlotWidget circuitSlot = new GhostCircuitSlotWidget(circuitInventory, 0, 79, 84);
        circuitSlot.setBackgroundTexture(GuiTextures.SLOT, GuiTextures.INT_CIRCUIT_OVERLAY);
        builder.widget(circuitSlot.setConsumer(this::getCircuitSlotTooltip));

        // Правая сетка 4x4 (16 слотов буфера входных предметов)
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                int idx = y * 4 + x;
                builder.widget(new SlotWidget(inputBuffer, idx, 98 + x * 18, 30 + y * 18, true, false)
                        .setBackgroundTexture(GuiTextures.SLOT));
            }
        }

        for (int i = 0; i < FLUID_TANKS; i++) {
            builder.widget(new TankWidget(fluidBuffer.getTankAt(i), 98 + i * 18, 106, 18, 18)
                    .setBackgroundTexture(GuiTextures.FLUID_SLOT)
                    .setAlwaysShowFull(true)
                    .setContainerClicking(true, true));
        }

        // Инвентарь игрока снизу
        builder.bindPlayerInventory(player.inventory, GuiTextures.SLOT, 8, 140);

        return builder.build(getHolder(), player);
    }

    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        if (shouldRenderOverlay()) {
            if (isOnline) {
                Textures.ME_INPUT_BUS_ACTIVE.renderSided(getFrontFacing(), renderState, translation, pipeline);
            } else {
                Textures.ME_INPUT_BUS.renderSided(getFrontFacing(), renderState, translation, pipeline);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setTag("Patterns", patternInventory.serializeNBT());
        data.setTag("InputBuffer", inputBuffer.serializeNBT());
        if (circuitInventory != null) {
            circuitInventory.write(data);
        }
        if (fluidBuffer != null) {
            data.setTag("FluidBuffer", fluidBuffer.serializeNBT());
        }
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("Patterns")) {
            patternInventory.deserializeNBT(data.getCompoundTag("Patterns"));
            // Если блок был загружен из старого сохранения на 9 слотов — расширяем обратно до 16
            if (patternInventory.getSlots() != PATTERN_SLOTS) {
                ItemStack[] saved = new ItemStack[patternInventory.getSlots()];
                for (int i = 0; i < saved.length; i++) {
                    saved[i] = patternInventory.getStackInSlot(i);
                }
                patternInventory.setSize(PATTERN_SLOTS);
                for (int i = 0; i < Math.min(saved.length, PATTERN_SLOTS); i++) {
                    patternInventory.setStackInSlot(i, saved[i]);
                }
            }
        }
        if (data.hasKey("FluidBuffer") && fluidBuffer != null) {
            fluidBuffer.deserializeNBT(data.getCompoundTag("FluidBuffer"));
        }
        if (circuitInventory != null) {
            circuitInventory.read(data);
        }
        patternsDirty = true;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.pattern_hatch.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.pattern_hatch.tooltip.2"));
        tooltip.add(I18n.format("gtvoidtech.machine.pattern_hatch.tooltip.3"));
    }

    @Override
    public boolean isWorkingEnabled() {
        return workingEnabled;
    }

    @Override
    public void setWorkingEnabled(boolean workingEnabled) {
        this.workingEnabled = workingEnabled;
        if (getWorld() != null && !getWorld().isRemote) {
            writeCustomData(GregtechDataCodes.WORKING_ENABLED, buf -> buf.writeBoolean(workingEnabled));
        }
    }

    private static class CircuitStrippedPattern implements ICraftingPatternDetails {

        private final ICraftingPatternDetails delegate;
        private final IAEItemStack[] filteredInputs;
        private final IAEItemStack[] filteredCondensedInputs;
        public final int circuitConfig;

        public CircuitStrippedPattern(ICraftingPatternDetails delegate) {
            this.delegate = delegate;
            int foundCircuit = -1;

            List<IAEItemStack> inputsList = new ArrayList<>();
            for (IAEItemStack stack : delegate.getInputs()) {
                if (stack != null && IntCircuitIngredient.isIntegratedCircuit(stack.createItemStack())) {
                    foundCircuit = IntCircuitIngredient.getCircuitConfiguration(stack.createItemStack());
                    inputsList.add(null);
                } else {
                    inputsList.add(stack);
                }
            }
            this.filteredInputs = inputsList.toArray(new IAEItemStack[0]);

            List<IAEItemStack> condensedList = new ArrayList<>();
            for (IAEItemStack stack : delegate.getCondensedInputs()) {
                if (stack != null && IntCircuitIngredient.isIntegratedCircuit(stack.createItemStack())) {
                    if (foundCircuit < 0) {
                        foundCircuit = IntCircuitIngredient.getCircuitConfiguration(stack.createItemStack());
                    }
                } else {
                    condensedList.add(stack);
                }
            }
            this.filteredCondensedInputs = condensedList.toArray(new IAEItemStack[0]);
            this.circuitConfig = foundCircuit;
        }

        @Override
        public ItemStack getPattern() {
            return delegate.getPattern();
        }

        @Override
        public boolean isValidItemForSlot(int slotIndex, ItemStack itemStack, World world) {
            return delegate.isValidItemForSlot(slotIndex, itemStack, world);
        }

        @Override
        public boolean isCraftable() {
            return delegate.isCraftable();
        }

        @Override
        public IAEItemStack[] getInputs() {
            return filteredInputs;
        }

        @Override
        public IAEItemStack[] getCondensedInputs() {
            return filteredCondensedInputs;
        }

        @Override
        public IAEItemStack[] getCondensedOutputs() {
            return delegate.getCondensedOutputs();
        }

        @Override
        public IAEItemStack[] getOutputs() {
            return delegate.getOutputs();
        }

        @Override
        public boolean canSubstitute() {
            return delegate.canSubstitute();
        }

        @Override
        public ItemStack getOutput(InventoryCrafting craftingInv, World world) {
            return delegate.getOutput(craftingInv, world);
        }

        @Override
        public int getPriority() {
            return delegate.getPriority();
        }

        @Override
        public void setPriority(int priority) {
            delegate.setPriority(priority);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj instanceof CircuitStrippedPattern) {
                return delegate.equals(((CircuitStrippedPattern) obj).delegate);
            }
            return delegate.equals(obj);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }
    }
}
