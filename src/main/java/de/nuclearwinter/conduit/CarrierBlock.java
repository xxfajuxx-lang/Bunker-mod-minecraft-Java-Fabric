package de.nuclearwinter.conduit;

import java.util.Set;
import net.minecraft.world.level.block.Block;

/** Voller Bunkerblock mit unsichtbar verlegten Leitungen. */
public class CarrierBlock extends Block implements ConduitCarrier {
    private final Set<ConduitType> types;

    public CarrierBlock(Properties properties, Set<ConduitType> types) {
        super(properties);
        this.types = types;
    }

    @Override
    public boolean carries(ConduitType type) {
        return types.contains(type);
    }
}
