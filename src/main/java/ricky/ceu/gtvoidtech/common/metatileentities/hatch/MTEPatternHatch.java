package ricky.ceu.gtvoidtech.common.metatileentities.hatch;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;

import gregtech.api.GTValues;
import gregtech.api.capability.GregtechDataCodes;
import gregtech.api.capability.GregtechTileCapabilities;
import gregtech.api.capability.impl.NotifiableItemStackHandler;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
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

/**
 * ME Pattern Hatch — GTCEu 2.8.10 + AE2UEL.
 * Ability: IMPORT_ITEMS. Output via Item/ME Output Bus.
 * Requires MixinMetaTileEntityHolderCrafting.
 */
public class MTEPatternHatch extends MetaTileEntityAEHostablePart<IAEItemStack>
        implements IMultiblockAbilityPart<IItemHandlerModifiable>, ICraftingProvider {

    public static final int PATTERN_SLOTS = 9;
    public static final int INPUT_BUFFER_SLOTS = 16;

    private final ItemStackHandler patternInventory = new ItemStackHandler(PATTERN_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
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

    private NotifiableItemStackHandler inputBuffer;
    private boolean patternsDirty = true;
    /** IControllable — required by MetaTileEntityAEHostablePart */
    private boolean workingEnabled = true;

    public MTEPatternHatch(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, GTValues.EV, false, IItemStorageChannel.class);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MTEPatternHatch(metaTileEntityId);
    }

    @Override
    protected void initializeInventory() {
        super.initializeInventory();
        this.inputBuffer = new NotifiableItemStackHandler(this, INPUT_BUFFER_SLOTS, this, false);
        this.importItems = this.inputBuffer;
    }

    // ===================== IControllable =====================

    @Override
    public boolean isWorkingEnabled() {
        return this.workingEnabled;
    }

    @Override
    public void setWorkingEnabled(boolean workingEnabled) {
        this.workingEnabled = workingEnabled;
        World world = this.getWorld();
        if (world != null && !world.isRemote) {
            writeCustomData(GregtechDataCodes.WORKING_ENABLED, buf -> buf.writeBoolean(workingEnabled));
        }
    }

    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing side) {
        if (capability == GregtechTileCapabilities.CAPABILITY_CONTROLLABLE) {
            return GregtechTileCapabilities.CAPABILITY_CONTROLLABLE.cast(this);
        }
        return super.getCapability(capability, side);
    }

    // ===================== Multiblock Ability =====================

    @Override
    public MultiblockAbility<IItemHandlerModifiable> getAbility() {
        return MultiblockAbility.IMPORT_ITEMS;
    }

    @Override
    public void registerAbilities(List<IItemHandlerModifiable> abilityList) {
        abilityList.add(this.inputBuffer);
    }

    // ===================== ICraftingProvider =====================

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        if (!workingEnabled || getWorld() == null) return;

        // Как DualityInterface: только при активном grid node
        AENetworkProxy proxy = getProxy();
        if (proxy == null || !proxy.isActive()) return;

        for (int i = 0; i < PATTERN_SLOTS; i++) {
            ItemStack stack = patternInventory.getStackInSlot(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof ItemEncodedPattern)) continue;

            ItemEncodedPattern item = (ItemEncodedPattern) stack.getItem();
            ICraftingPatternDetails details = item.getPatternForItem(stack, getWorld());
            if (details == null) continue;

            // medium = this (hatch), чтобы pushPattern пришёл сюда
            helper.addCraftingOption(this, details);
        }
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails patternDetails, InventoryCrafting table) {
        if (!isOnline || !workingEnabled) return false;

        for (int i = 0; i < table.getSizeInventory(); i++) {
            ItemStack stack = table.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            ItemStack remaining = insertIntoHandler(inputBuffer, stack.copy());
            if (!remaining.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isBusy() {
        if (!workingEnabled) return true;
        for (int i = 0; i < inputBuffer.getSlots(); i++) {
            if (!inputBuffer.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * AE2UEL ctor: MENetworkCraftingPatternChange(ICraftingProvider, IGridNode)
     * NOT (provider, AENetworkProxy).
     */
    public void notifyPatternChange() {
        patternsDirty = true;
        postPatternChangeEvent();
    }

    private void postPatternChangeEvent() {
        if (getWorld() == null || getWorld().isRemote) return;

        AENetworkProxy proxy = getProxy();
        if (proxy == null || proxy.getNode() == null) return;

        try {
            // AE2UEL: (ICraftingProvider, IGridNode)
            // После mixin provider на grid — holder; medium в addCraftingOption — this.
            // Event только триггерит updatePatterns() по всем provider'ам.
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

    // ===================== Update =====================

    private boolean wasOnline;

    @Override
    public void update() {
        super.update();
        if (getWorld() == null || getWorld().isRemote) return;

        if (shouldSyncME()) {
            boolean online = updateMEStatus();
            // при подключении/отключении от ME — обновить список craftable
            if (online != wasOnline) {
                wasOnline = online;
                patternsDirty = true;
            }
        }

        if (patternsDirty) {
            patternsDirty = false;
            postPatternChangeEvent();
        }
    }

    @Override
    public void gridChanged() {
        notifyPatternChange();
    }

    @NotNull
    @Override
    public AECableType getCableConnectionType(@NotNull AEPartLocation part) {
        if (part.getFacing() != this.getFrontFacing()) {
            return AECableType.NONE;
        }
        return AECableType.SMART;
    }

    // ===================== GUI =====================

    @Override
    protected ModularUI createUI(EntityPlayer player) {
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 176, 186)
                .label(8, 6, getMetaFullName());

        builder.dynamicLabel(8, 16, () -> isOnline
                ? I18n.format("gregtech.gui.me_network.online")
                : I18n.format("gregtech.gui.me_network.offline"), 0x404040);

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                int idx = y * 3 + x;
                builder.widget(new SlotWidget(patternInventory, idx, 8 + x * 18, 40 + y * 18, true, true)
                        .setBackgroundTexture(GuiTextures.SLOT));
            }
        }

        for (int i = 0; i < Math.min(8, INPUT_BUFFER_SLOTS); i++) {
            builder.widget(new SlotWidget(inputBuffer, i, 80 + (i % 4) * 18, 40 + (i / 4) * 18, true, false)
                    .setBackgroundTexture(GuiTextures.SLOT));
        }

        builder.bindPlayerInventory(player.inventory, GuiTextures.SLOT, 8, 104);
        return builder.build(getHolder(), player);
    }

    // ===================== Render =====================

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

    // ===================== NBT / Sync =====================

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setTag("Patterns", patternInventory.serializeNBT());
        data.setTag("InputBuffer", inputBuffer.serializeNBT());
        data.setBoolean("WorkingEnabled", workingEnabled);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("Patterns")) {
            patternInventory.deserializeNBT(data.getCompoundTag("Patterns"));
        }
        if (data.hasKey("InputBuffer")) {
            inputBuffer.deserializeNBT(data.getCompoundTag("InputBuffer"));
        }
        if (data.hasKey("WorkingEnabled")) {
            workingEnabled = data.getBoolean("WorkingEnabled");
        }
        patternsDirty = true;
    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeBoolean(workingEnabled);
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.workingEnabled = buf.readBoolean();
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == GregtechDataCodes.WORKING_ENABLED) {
            this.workingEnabled = buf.readBoolean();
        }
    }

    // ===================== Tooltip =====================

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.pattern_hatch.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.pattern_hatch.tooltip.2"));
        tooltip.add(I18n.format("gtvoidtech.machine.pattern_hatch.tooltip.3"));
    }
}
