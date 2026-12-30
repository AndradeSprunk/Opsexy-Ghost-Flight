package br.andrade.flight.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value=class_638.class, remap=false)
public interface WorldAccess {
    @Accessor("field_37951") class_7202 getPendingUpdateManager();
}
