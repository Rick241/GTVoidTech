package ricky.ceu.gtvoidtech.api.capability;

public interface IQubitContainer {

    // Текущее колличество кубитов хранится
    long getQubitStored();

    // Сколько кубитов вмещается
    long getQubitCapacity();

    // Пропускная способность кубитов в тик (8, 16, 32, 64)
    long getQubitPerTick();

    // Добавляет колличество кубитов в буффер и возвращает фактическое колличество
    long addQubit(long amount);

    // Забирает кубиты из буфера и возвращает фактическое колличество
    long removeQubit(long amount);

    // Позволяет сделать люк выходным
    boolean isOutput();
}
