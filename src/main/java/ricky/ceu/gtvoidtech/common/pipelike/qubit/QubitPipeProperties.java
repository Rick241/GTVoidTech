package ricky.ceu.gtvoidtech.common.pipelike.qubit;

import java.util.Objects;

public class QubitPipeProperties {

    public static final QubitPipeProperties INSTANCE = new QubitPipeProperties(16);

    private final int maxQubitPerTick;

    public QubitPipeProperties(int maxQubitPerTick) {
        this.maxQubitPerTick = maxQubitPerTick;
    }

    public int getMaxQubitPerTick() {
        return maxQubitPerTick;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof QubitPipeProperties)) return false;
        QubitPipeProperties that = (QubitPipeProperties) o;
        return maxQubitPerTick == that.maxQubitPerTick;
    }

    @Override
    public int hashCode() {
        return Objects.hash(maxQubitPerTick);
    }
}
