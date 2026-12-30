package br.andrade.flight.mixin;
import br.andrade.flight.GhostAddon;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=class_743.class, remap=false)
abstract class BounceInput extends class_744 {
    @Inject(method="method_3129()V", at=@At("TAIL"))
    private void andrade$bounce(CallbackInfo ci) {
        int tick=GhostAddon.bounceTick;
        if(tick <= 0 || class_310.method_1551().field_1755!=null) return;
        var keys=field_54155;
        boolean left=keys.comp_3161(), right=keys.comp_3162();
        field_54155=new class_10185(true,false,left,right,tick!=3,keys.comp_3164(),true);
        field_55868=new class_241(left==right?0f:left?1f:-1f,1f).method_35581();
    }
}
