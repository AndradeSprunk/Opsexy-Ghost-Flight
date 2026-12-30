package br.andrade.flight;
import br.andrade.flight.mixin.WorldAccess;
import net.minecraft.*;
import java.util.function.Predicate;

public final class Bridge {
    public static class_310 mc(){return class_310.method_1551();}
    public static int getServerSelectedSlot(){return mc().field_1724.method_31548().method_67532();}
    public static int findHotbarSlot(class_1792 item){return findHotbarSlot(s->s.method_31574(item));}
    public static int findHotbarSlot(Predicate<class_1799> test){
        var inv=mc().field_1724.method_31548();
        for(int i=0;i<9;i++) if(test.test(inv.method_5438(i))) return i;
        return -1;
    }
    public static int nextPredictionSequence(){
        try(var pending=((WorldAccess)mc().field_1687).getPendingUpdateManager().method_41937()){
            return pending.method_41942();
        }
    }
    private static boolean switched;
    static void clearSlot(){ switched=false; }
    static void restoreSlot(){
        if(switched && mc().field_1724!=null) sendDirect(new class_2868(getServerSelectedSlot()));
        switched=false;
    }
    public static void sendDirect(class_2596<?> packet){
        if(packet instanceof class_2868 slot) switched=slot.method_12442()!=getServerSelectedSlot();
        var net=mc().method_1562();
        if(net!=null) net.method_52787(packet);
    }
    public static boolean olderEq_1_20_6(){
        try { return Via.compatible(); }
        catch(LinkageError | RuntimeException unsupported){return false;}
    }
    private static final class Via {
        static boolean compatible(){
            var target=com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator.getTargetVersion();
            return target!=null && target.olderThanOrEqualTo(com.viaversion.viaversion.api.protocol.version.ProtocolVersion.v1_20_5);
        }
    }
}
