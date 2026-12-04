package ricky.ceu.gtvoidtech.common.metatileentities.hatch;

import java.util.Arrays;
import java.util.List;

import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.GregtechDataCodes;
import gregtech.api.capability.impl.GhostCircuitItemStackHandler;
import gregtech.api.capability.impl.ItemHandlerList;
import gregtech.api.capability.impl.NotifiableItemStackHandler;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.GhostCircuitSlotWidget;
import gregtech.api.gui.widgets.ImageWidget;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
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

    private boolean workingEnabled = true;
    private boolean wasOnline = false;
    private boolean patternsDirty = true;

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

        // Передаём многоблоку объединённый инвентарь (предметы + интегральная схема)
        this.importItems = this.combinedImportHandler;
        this.itemInventory = this.combinedImportHandler;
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
            if (details != null) helper.addCraftingOption(this, details);
        }
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails patternDetails, InventoryCrafting table) {
        if (!isOnline) return false;
        for (int i = 0; i < table.getSizeInventory(); i++) {
            ItemStack stack = table.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            // Если в шаблон по ошибке положили реальную интегральную схему — не засоряем ей буфер
            if (IntCircuitIngredient.isIntegratedCircuit(stack)) continue;

            ItemStack remaining = insertIntoHandler(inputBuffer, stack.copy());
            if (!remaining.isEmpty()) return false;
            MultiblockControllerBase controller = getController();
            if (controller != null) {
                controller.getNotifiedItemInputList().add(this.combinedImportHandler);
            }
        }
        return true;

    }

    @Override
    public boolean isBusy() {
        for (int i = 0; i < inputBuffer.getSlots(); i++) {
            if (!inputBuffer.getStackInSlot(i).isEmpty()) return true;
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
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 176, 202)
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



        // Инвентарь игрока снизу
        builder.bindPlayerInventory(player.inventory, GuiTextures.SLOT, 8, 118);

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
        if (data.hasKey("InputBuffer")) inputBuffer.deserializeNBT(data.getCompoundTag("InputBuffer"));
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
}