import java.nio.file.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.commons.*;

/** Repackages only the two movement utilities and timer from the local 1.21.11 client. */
public class Port implements Opcodes {
    static final String BASE="dev/opsexy/client/", DST="br/andrade/flight/", BRIDGE=DST+"Bridge";
    public static void main(String[] args) throws Exception {
        try(ZipFile z=new ZipFile(args[0])){
            for(String name:new String[]{"ElapsedTimer","ElapsedTimer$1","movement/GhostBlocks","movement/GhostBlocks$KeepItem","movement/RiptideBoost","movement/RiptideBoost$Phase"}){
                String entry=BASE+"utils/"+name+".class";
                var n=new ClassNode();
                try(var stream=z.getInputStream(z.getEntry(entry))){new ClassReader(stream).accept(n,0);}
                n.methods.removeIf(m->m.name.equals("warnIfMissing"));
                for(var m:n.methods) for(var i:m.instructions.toArray()){
                    if(i instanceof FieldInsnNode f && f.owner.equals(BASE+"ClientContext") && f.name.equals("inventoryStateManager")) m.instructions.remove(i);
                    if(!(i instanceof MethodInsnNode call) || !call.owner.startsWith(BASE)) continue;
                    if(call.name.equals("getTargetVersion")){m.instructions.remove(i);continue;}
                    switch(call.name) {
                        case "mc","olderEq_1_20_6","getServerSelectedSlot","findHotbarSlot","nextPredictionSequence","sendDirect" -> {
                            call.owner=BRIDGE;call.itf=false;call.setOpcode(INVOKESTATIC);
                        }
                    }
                }
                var remap=new Remapper(ASM9) {
                    public String map(String src) {
                        if(src.equals("dev/opsexy/mixin/ClientLevelAccessor")) return DST+"mixin/WorldAccess";
                        if(src.startsWith(BASE+"utils/")) return DST+"engine/"+src.substring(src.lastIndexOf('/')+1);
                        if(src.startsWith("dev/opsexy/")) throw new IllegalArgumentException(src);
                        return src;
                    }
                };
                var w=new ClassWriter(0);
                n.accept(new ClassRemapper(w,remap));
                var out=Path.of(args[1],remap.map(n.name)+".class");
                Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
            }
        }
    }
}
