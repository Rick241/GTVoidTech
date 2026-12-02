package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import java.util.List;

import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.recipeproperties.IRecipePropertyStorage;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.unification.material.Materials;
import gregtech.client.renderer.texture.cube.OrientedOverlayRenderer;
import gregtech.client.renderer.texture.cube.SimpleOverlayRenderer;
import gregtech.common.blocks.BlockBoilerCasing;
import gregtech.common.blocks.BlockMultiblockCasing;
import gregtech.common.blocks.BlockTurbineCasing;
import gregtech.common.blocks.MetaBlocks;

import gregicality.multiblocks.api.capability.impl.GCYMMultiblockRecipeLogic;
import gregicality.multiblocks.api.metatileentity.GCYMRecipeMapMultiblockController;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

public class VTBedrockCrusher extends VTMultiblockController {

    // Поле в классе VTBedrockCrusher:
    private int motorTier = 0;

    public VTBedrockCrusher(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.BEDROCK_CRUSHER_RECIPES);
        this.recipeMapWorkable = new GCYMMultiblockRecipeLogic(this) {
            @Override
            protected void modifyOverclockPre(@NotNull int[] values, @NotNull IRecipePropertyStorage storage) {
                super.modifyOverclockPre(values, storage);
                // values[0] = EUt (энергопотребление), values[1] = duration (время в тиках)
                if (motorTier > 0) {
                    double speedMultiplier = Math.pow(0.90, motorTier);   // -10% времени за тир
                    double energyMultiplier = Math.pow(1.05, motorTier);  // +5% EU/t за тир

                    values[1] = Math.max(1, (int) Math.round(values[1] * speedMultiplier));
                    values[0] = Math.max(1, (int) Math.round(values[0] * energyMultiplier));
                }
            }
        };
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.motorTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.MOTOR_TIER_KEY, 0);
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.motorTier = 0;
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTBedrockCrusher(metaTileEntityId);
    }


    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        if (nextBlockPos != null) {
            textList.add(new TextComponentString(
                    TextFormatting.GREEN + I18n.format("gtvoidtech.gui.bedrock.found")
                            + TextFormatting.WHITE + " " + nextBlockPos.getX() + ", "
                            + nextBlockPos.getY() + ", " + nextBlockPos.getZ()));
        } else {
            String coords = lastScanStart != null
                    ? (lastScanStart.getX() + ", " + lastScanStart.getY() + ", " + lastScanStart.getZ())
                    : "?";
            textList.add(new TextComponentString(
                    TextFormatting.RED + I18n.format("gtvoidtech.gui.bedrock.not_found")
                            + TextFormatting.GRAY + " (" + coords + ")"));
        }
        textList.add(new TextComponentString(
                TextFormatting.GRAY + I18n.format("gtvoidtech.gui.bedrock.layers")
                        + ": " + TextFormatting.AQUA + bedrockLayers));
        textList.add(new TextComponentString(
                TextFormatting.GRAY + I18n.format("gtvoidtech.gui.bedrock.destroyed")
                        + ": " + destroyedCount + "/" + MAX_DEPTH));
        if (!recipeMapWorkable.isActive() && recipeMapWorkable.isWorkingEnabled()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.bedrock.need_fluid")));
        }
    }

    private void syncScanStatus() {
        if (getWorld() == null || getWorld().isRemote) return;
        writeCustomData(101, buf -> {
            buf.writeBoolean(nextBlockPos != null);
            if (nextBlockPos != null) {
                buf.writeBlockPos(nextBlockPos);
            }
            if (lastScanStart != null) {
                buf.writeBoolean(true);
                buf.writeBlockPos(lastScanStart);
            } else {
                buf.writeBoolean(false);
            }
            buf.writeByte(destroyedCount);
            buf.writeByte(bedrockLayers);
        });
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                .aisle("     ", "F   F", "KOEIC", "FVVVF", "FCCCF", "FCCCF", "FCCCF", "FCCCF", "FVVVF", "CCCCC")
                .aisle("  Q  ", "  C  ", "CCCCC", "VACAV", "CACAC", "CACAC", "CCCCC", "CPPPC", "VAAAV", "CCCCC")
                .aisle(" Q Q ", " C C ", "CCGCC", "VCGCV", "CCGCC", "CCGCC", "CCGCC", "CPGPC", "VAGAV", "CCCCC")
                .aisle("  Q  ", "  C  ", "CCCCC", "VACAV", "CACAC", "CACAC", "CCCCC", "CPPPC", "VAAAV", "CCCCC")
                .aisle("     ", "F   F", "CCSNC", "FVVVF", "FCCCF", "FCCCF", "FCCCF", "FCCCF", "FVVVF", "CCCCC")
                .where('S', selfPredicate())
                .where('C', states(getCasingState()))
                .where('F', frames(Materials.Steel))
                .where('V', states(getCasingState4()))
                .where('G', states(getCasingState5()))
                .where('P', states(getPipeCasingState()))
                .where('A', air())
                .where('Q', blocks(Blocks.BEDROCK, Blocks.BEDROCK))
                .where(' ', any())
                .where('O', abilities(MultiblockAbility.EXPORT_ITEMS))
                .where('I', abilities(MultiblockAbility.IMPORT_FLUIDS))
                .where('E', abilities(MultiblockAbility.INPUT_ENERGY))
                .where('K', abilities(MultiblockAbility.MAINTENANCE_HATCH))
                .where('N', GTVoidTechTraceabilityPredicate.motorCasings())
                .build();
    }

    @Override
    public boolean isParallel() {
        return false;
    }

    @Override
    public boolean isTiered() {
        return true;
    }

    private static IBlockState getCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(VTBlockLargeMultiblockCasing.CasingType.BEDROCK_CRUSHER_CASING);
    }

    private IBlockState getPipeCasingState() {
        return MetaBlocks.BOILER_CASING.getState(BlockBoilerCasing.BoilerCasingType.STEEL_PIPE);
    }

    private static IBlockState getCasingState4() {
        return MetaBlocks.MULTIBLOCK_CASING.getState(BlockMultiblockCasing.MultiblockCasingType.GRATE_CASING);
    }

    private static IBlockState getCasingState5() {
        return MetaBlocks.TURBINE_CASING.getState(BlockTurbineCasing.TurbineCasingType.STEEL_GEARBOX);
    }

    @Override
    public SimpleOverlayRenderer getBaseTexture(IMultiblockPart iMultiblockPart) {
        return VTTextures.BEDROCK_CRUSHER_CASING;
    }

    @Override
    protected @NotNull OrientedOverlayRenderer getFrontOverlay() {
        return VTTextures.BEDROCK_CRUSHER_OVERLAY;
    }

    @Override
    public BlockPos getPos() {
        return super.getPos();
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World player, List<String> tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);

        // Добавляем описание (видно всегда)
        tooltip.add(I18n.format("gtvoidtech.machine.bedrock_crusher.description1"));
        tooltip.add(I18n.format("gtvoidtech.machine.bedrock_crusher.description2"));
        tooltip.add(I18n.format("gtvoidtech.machine.bedrock_crusher.description3"));
    }

    private static final int MAX_DEPTH = 5;          // максимальное число разрушаемых бедроков
    private int destroyedCount = 0;                  // сколько бедроков уже сломано
    private int totalDestroyed = 0;                  // сколько всего блоков сломано (включая обычные)
    private boolean wasAtMax = false;                // флаг ожидания разрушения после завершения рецепта
    private int completionTicks = 0;                 // счётчик тиков после завершения

    // Кэшированная информация о следующем блоке (обновляется только при изменениях)
    private BlockPos nextBlockPos = null;
    private BlockPos lastScanStart = null;
    private boolean nextBlockIsBedrock = false;
    private int bedrockLayers = 0;

    // ------------------------------------------------------------
    // Инициализация
    // ------------------------------------------------------------
    @Override
    public void onLoad() {
        super.onLoad();
        updateNextBlockCache();    // находим первый блок при загрузке
    }

    // ------------------------------------------------------------
    // Основной update – без сканирования мира каждый тик
    // ------------------------------------------------------------
    @Override
    public void update() {
        super.update();
        if (getWorld() == null || getWorld().isRemote) return;

        // Обновляем кэш, если структура собрана и цель ещё не найдена
        if (isStructureFormed() && nextBlockPos == null) {
            updateNextBlockCache();
        }
        // Нет бедрока — блокируем пуск, сбрасываем прогресс и счётчик
        if (isStructureFormed() && bedrockLayers == 0) {
            boolean changed = false;
            if (destroyedCount != 0) {
                destroyedCount = 0;
                totalDestroyed = 0;
                changed = true;
            }
            if (this.recipeMapWorkable.isWorkingEnabled() || this.recipeMapWorkable.isActive()) {
                this.recipeMapWorkable.setWorkingEnabled(false);
                this.recipeMapWorkable.invalidate();
                changed = true;
            }
            if (changed) syncScanStatus();
        }

        GCYMMultiblockRecipeLogic logic = (GCYMMultiblockRecipeLogic) this.recipeMapWorkable;
        int currentProgress = logic.getProgress();
        int maxProgress = logic.getMaxProgress();

        // ----- Обработка завершения рецепта с задержкой 2 тика -----
        if (maxProgress > 0) {
            // Если прогресс достиг максимума и мы ещё не в режиме ожидания
            if (currentProgress >= maxProgress && !wasAtMax) {
                wasAtMax = true;
                completionTicks = 0;
                
            }
            // Если ожидание активно, считаем тики
            if (wasAtMax) {
                completionTicks++;
                if (completionTicks >= 2) {
                    
                    destroyNextBlock();           // уничтожаем кэшированный блок
                    wasAtMax = false;
                    completionTicks = 0;
                    // setActive = false;
                }
            }
        } else {
            // Нет активного рецепта – сбрасываем таймер
            wasAtMax = false;
            completionTicks = 0;

        }
    }

    // ------------------------------------------------------------
    // Обновление кэша: поиск следующего блока (вызывается редко)
    // ------------------------------------------------------------
    /**
     * Ищет следующий блок для разрушения.
     * Контроллер смотрит наружу, структура — сзади.
     * Центр (G) = 2 блока назад от контроллера, на 2 ниже его уровня.
     * Сканируем вниз до Y=0.
     */
    private void updateNextBlockCache() {
        World world = getWorld();
        if (world == null) return;

        EnumFacing front = getFrontFacing();
        if (front == EnumFacing.UP || front == EnumFacing.DOWN) {
            front = EnumFacing.NORTH;
        }

        // Задняя сторона контроллера = противоположное направление взгляда
        EnumFacing back = front.getOpposite();

        // Центр структуры: 2 блока назад, на 2 ниже уровня G
        BlockPos scanStart = getPos()
                .offset(back, 2)
                .down(2);
        lastScanStart = scanStart;
        syncScanStatus();

        bedrockLayers = 0;
        nextBlockPos = null;
        nextBlockIsBedrock = false;

        // Считаем слои бедрока и берём самый верхний
        for (int y = scanStart.getY(); y >= 0; y--) {
            BlockPos checkPos = new BlockPos(scanStart.getX(), y, scanStart.getZ());
            if (world.getBlockState(checkPos).getBlock() == Blocks.BEDROCK) {
                bedrockLayers++;
                if (nextBlockPos == null && destroyedCount < MAX_DEPTH) {
                    nextBlockPos = checkPos;
                    nextBlockIsBedrock = true;
                }
            }
        }
        syncScanStatus();
    }

    // ------------------------------------------------------------
    // Разрушение одного блока (использует кэшированную позицию)
    // ------------------------------------------------------------
    private void destroyNextBlock() {
        World world = getWorld();
        if (world == null || world.isRemote) return;
        if (nextBlockPos == null) {
            
            return;
        }

        BlockPos targetPos = nextBlockPos;

        // Удаляем блок
        assert Blocks.AIR != null;
        world.setBlockState(targetPos, Blocks.AIR.getDefaultState(), 3);

        // Обновляем счётчики
        if (nextBlockIsBedrock) {
            destroyedCount++;
            totalDestroyed++;
            syncDestroyedCount();
            
        } else {
            totalDestroyed++;
            
        }

        // После разрушения обновляем кэш, чтобы найти следующий блок
        updateNextBlockCache();

        // Если после обновления кэша блоков нет – работа отключится в следующем тике
        // (или можно сразу выключить, но оставим как есть)
    }

    // ------------------------------------------------------------
    // Синхронизация с клиентом (только количество бедроков)
    // ------------------------------------------------------------
    private void syncDestroyedCount() {
        if (!getWorld().isRemote) {
            writeCustomData(100, buf -> {
                buf.ensureWritable(1);
                buf.writeByte(destroyedCount);
            buf.writeByte(bedrockLayers);
            });
        }
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == 100 && buf.readableBytes() >= 1) {
            destroyedCount = buf.readByte();
        }
        if (dataId == 101) {
            boolean found = buf.readBoolean();
            nextBlockPos = found ? buf.readBlockPos() : null;
            boolean hasStart = buf.readBoolean();
            lastScanStart = hasStart ? buf.readBlockPos() : null;
            destroyedCount = buf.readByte();
            if (buf.readableBytes() >= 1) bedrockLayers = buf.readByte();
        }
    }
}
