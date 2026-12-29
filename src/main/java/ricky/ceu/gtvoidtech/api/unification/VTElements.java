package ricky.ceu.gtvoidtech.api.unification;

import static gregtech.api.unification.Elements.add;

import gregtech.api.unification.Element;
import gregtech.api.unification.Elements;

public class VTElements {

    // Элемент для материала Unknown (неизвестная пыль до анализа в Масс-Спектрометре)
    // §5§kV — мерцающий фиолетовый символ, означающий неизвестную структуру
    public static final Element v = Elements.add(4, 6, -1, null, "unknown_void", "\u00a75\u00a7kV", false);

    // Элемент для материала vda (известный сплав после анализа)
    public static final Element vda = Elements.add(4, 6, -1, null, "voidalloy", "vda", false);

    // Остальные элементы без изменений
    public static final Element Vd = add(600, 700, -1, null, "voidDust", "vd", false);
    public static final Element bd = add(200, 240, -1, null, "bedrockDust", "bd", false);
    public static final Element Ad = add(150, 220, -1, null, "adamantium", "Ad", false);

    public static void init() {
        // Вызов метода гарантирует загрузку статических полей класса
    }
}
