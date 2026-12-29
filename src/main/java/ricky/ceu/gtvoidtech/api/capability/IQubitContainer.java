package ricky.ceu.gtvoidtech.api.capability;

import net.minecraft.nbt.NBTTagCompound;

public interface IQubitContainer {

    // Текущее количество хранящихся кубитов
    long getQubitStored();

    // Сколько кубитов вмещается
    long getQubitCapacity();

    // Пропускная способность кубитов в тик (8, 16, 32, 64)
    long getQubitPerTick();

    // Добавляет количество кубитов в буфер и возвращает фактическое количество
    long addQubit(long amount);

    // Забирает кубиты из буфера и возвращает фактическое количество
    long removeQubit(long amount);

    // Позволяет сделать люк выходным
    boolean isOutput();

    // Сериализация для IStorage capability
    NBTTagCompound serializeNBT();

    void deserializeNBT(NBTTagCompound compound);
}
