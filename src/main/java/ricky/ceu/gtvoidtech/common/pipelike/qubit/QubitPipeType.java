package ricky.ceu.gtvoidtech.common.pipelike.qubit;

import gregtech.api.pipenet.block.IPipeType;

public enum QubitPipeType implements IPipeType<QubitPipeProperties> {

    BASIC("basic", 0.375f, 16),
    ADVANCED("advanced", 0.5f, 64),
    QUANTUM("quantum", 0.625f, 256);

    public static final QubitPipeType[] VALUES = values();

    private final String name;
    private final float thickness;
    private final QubitPipeProperties properties;

    QubitPipeType(String name, float thickness, int maxQubitPerTick) {
        this.name = name;
        this.thickness = thickness;
        this.properties = new QubitPipeProperties(maxQubitPerTick);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public float getThickness() {
        return thickness;
    }

    @Override
    public QubitPipeProperties modifyProperties(QubitPipeProperties baseProperties) {
        return properties;
    }

    public QubitPipeProperties getProperties() {
        return properties;
    }

    @Override
    public boolean isPaintable() {
        return true;
    }
}
