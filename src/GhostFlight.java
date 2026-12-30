package br.andrade.flight;

import br.andrade.flight.engine.*;
import meteordevelopment.meteorclient.events.entity.player.*;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.*;

abstract class GhostFlight extends Module {
    private final boolean bounce;
    private final Setting<Boolean> ghost,anyHeight,lock,auto;
    private final Setting<Integer> speed,pitch;
    private final RiptideBoost boost=new RiptideBoost();
    GhostFlight other;
    private volatile long correctedAt;
    private String lastWarning;
    private class_746 owner;
    private float originalPitch;
    private boolean changedPitch,prepared;
    private int inputs;
    private String status;

    GhostFlight(boolean bounce,String name,String description){
        super(GhostAddon.TAB,name,description);
        this.bounce=bounce;
        var sg=settings.getDefaultGroup();
        ghost=sg.add(new BoolSetting.Builder().name("ghost-block").description("BlockDesync do Opsexy. Permite usar o balde fora da chuva.").defaultValue(true).build());
        anyHeight=sg.add(new BoolSetting.Builder().name("any-height").description("Usa um bloco sólido da barra para impulsionar longe do chão.").defaultValue(true).visible(ghost::get).build());
        speed=sg.add(new IntSetting.Builder().name("max-speed").description("Suspende novos impulsos a partir desta velocidade em km/h.").defaultValue(300).range(100,500).sliderRange(100,500).build());
        if(bounce){
            var bg=settings.createGroup("Bounce");
            lock=bg.add(new BoolSetting.Builder().name("pitch-lock").description("Mantém a inclinação do voo sem prender a câmera.").defaultValue(false).build());
            auto=bg.add(new BoolSetting.Builder().name("auto-pitch").description("Alterna a inclinação conforme a queda.").defaultValue(true).visible(lock::get).build());
            pitch=bg.add(new IntSetting.Builder().name("bounce-pitch").description("Inclinação fixa em graus.").defaultValue(90).range(-90,90).sliderRange(-90,90).visible(()->lock.get()&&!auto.get()).build());
        } else { lock=auto=null; pitch=null; }
    }

    @Override public void onActivate(){
        if(other!=null && other.isActive()) other.toggle();
        correctedAt=0;
        clear();
    }
    @Override public void onDeactivate(){clear();}
    @EventHandler private void leave(GameLeftEvent event){clear();}
    @Override public String getInfoString(){return status;}

    private void restorePitch(){
        if(changedPitch && owner!=null) owner.method_36457(originalPitch);
        changedPitch=false;
    }
    private void stopInput(){
        inputs=0;
        if(bounce) GhostAddon.bounceTick=0;
    }
    private void clear(){
        restorePitch();
        if(owner!=null && owner==mc.field_1724 && mc.method_1562()!=null) Bridge.restoreSlot();
        Bridge.clearSlot();
        owner=null;
        boost.reset();
        stopInput();
        prepared=false;
        status=null;
        lastWarning=null;
    }
    private void note(String issue){
        if(issue!=null && !issue.equals(lastWarning)) warning("%s",issue);
        lastWarning=issue;
    }
    private boolean manualFlight(class_746 p){
        return !bounce && p!=null && mc.field_1755==null && p.method_6128()
            && p.method_6047().method_31574(class_1802.field_8547);
    }
    @EventHandler private void interact(InteractItemEvent e){
        if(e.hand==class_1268.field_5808 && manualFlight(mc.field_1724)) e.toReturn=class_1269.field_5814;
    }
    @EventHandler private void correction(PacketEvent.Receive e){
        if(e.packet instanceof class_2708 || e.packet instanceof class_5892) correctedAt=System.nanoTime();
    }
    private String problem(class_746 p){
        if(!class_1309.method_63624(p.method_6118(class_1304.field_6174),class_1304.field_6174)) return "Equipe uma elytra em condições de uso.";
        String missing=RiptideBoost.missingRequirement(ghost.get());
        if(missing!=null) return switch(missing){
            case "riptide trident in the hotbar" -> "Coloque um tridente com Correnteza na barra rápida.";
            case "golden apple, shield or spyglass in the hotbar" -> "Coloque uma maçã dourada, um escudo ou uma luneta na barra rápida.";
            case "joining as 1.20.4 (ViaFabricPlus)" -> "Selecione 1.20.4 no ViaFabricPlus antes de entrar no mundo.";
            case "rain, or BlockDesync on" -> "Fora da chuva, ligue Ghost Block.";
            case "water bucket in the hotbar" -> "Coloque um balde de água na barra rápida.";
            default -> "Falta o requisito: "+missing;
        };
        return null;
    }

    @EventHandler private void pre(TickEvent.Pre e){
        restorePitch();
        prepared=false;
        var p=mc.field_1724;
        if(p!=owner){clear();owner=p;}
        if(p==null || mc.field_1687==null || mc.method_1562()==null || !p.method_5805() || p.method_7325()
            || p.method_5765() || mc.field_1755!=null || p.method_31549().field_7479 || p.method_5715()){
            clear();return;
        }
        boolean manual=manualFlight(p) && mc.field_1690.field_1904.method_1434();
        boolean wanted=bounce || manual;
        boolean air=ghost.get() && anyHeight.get();
        String problem=problem(p);
        if(problem!=null){
            note(problem);status="Aguardando";stopInput();boost.reset();Bridge.restoreSlot();return;
        }
        if(air && !mc.field_1687.method_8419() && Bridge.findHotbarSlot(GhostBlocks::isFullBlock)<0)
            note("Para usar Any Height, coloque um bloco sólido na barra. Por enquanto, voe perto do chão.");
        else note(null);
        var v=p.method_18798();
        boolean gliding=p.method_6128();
        boolean ground=p.method_24828();
        boolean liquid=p.method_5799() || p.method_5771();
        boolean canControl=!liquid && !p.method_6115();
        boolean ready=correctedAt==0 || System.nanoTime()-correctedAt>=1_000_000_000L;
        double kmh=(bounce?Math.hypot(v.field_1352,v.field_1350):v.method_1033())*72;
        boolean allow=wanted && gliding && canControl && !ground && ready && kmh<speed.get() && (!bounce || !p.field_5976);
        boost.setAirBlock(air);
        boost.preTick(p,allow,ghost.get(),bounce?0:p.method_36455());
        if(!allow || boost.getPitchOverride()==null) Bridge.restoreSlot();
        if(bounce && canControl && ready){
            GhostAddon.bounceTick=++inputs;
            p.method_5728(true);
            if(!gliding && !ground){
                Bridge.sendDirect(new class_2848(p,class_2848.class_2849.field_12982));
                p.method_23669();
            }
        } else stopInput();
        Float angle=boost.getPitchOverride();
        if(angle==null && bounce && inputs>0 && lock.get()) angle=auto.get()?(v.field_1351>-.2?90f:2f):pitch.get().floatValue();
        if(angle!=null){
            originalPitch=p.method_36455();
            changedPitch=true;
            p.method_36457(angle);
        }
        prepared=true;
        status=!ready?"Pausa":!bounce&&!manual?"Manual":Math.round(kmh)+" km/h";
    }

    @EventHandler private void before(SendMovementPacketsEvent.Pre e){
        if(prepared && owner!=null && owner==mc.field_1724 && boost.getPitchOverride()!=null) boost.beforeMovementPacket(owner);
    }
    @EventHandler private void after(SendMovementPacketsEvent.Post e){
        if(prepared && owner!=null && owner==mc.field_1724 && boost.getPitchOverride()!=null) boost.afterMovementPacket();
        restorePitch();
        prepared=false;
    }
    @EventHandler private void post(TickEvent.Post e){restorePitch();prepared=false;}
}
