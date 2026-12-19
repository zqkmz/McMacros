package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IChunkSection;

@Mixin(LevelChunkSection.class)
@DocletIgnore
public class MixinChunkSelection implements IChunkSection {

    @Shadow
    private short nonEmptyBlockCount;

    @Shadow
    private short tickingBlockCount;

    @Shadow
    private short tickingFluidCount;

    @Override
    public short mcmacros_getNonEmptyBlockCount() {
        return nonEmptyBlockCount;
    }

    @Override
    public short mcmacros_getRandomTickableBlockCount() {
        return tickingBlockCount;
    }

    @Override
    public short mcmacros_getNonEmptyFluidCount() {
        return tickingFluidCount;
    }

}
