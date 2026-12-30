package br.andrade.flight;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.*;
import net.minecraft.class_1802;

public final class GhostAddon extends MeteorAddon {
    static final Category TAB=new Category("Opsexy",class_1802.field_8547.method_7854());
    public static int bounceTick;
    @Override public void onRegisterCategories(){Modules.registerCategory(TAB);}
    @Override public void onInitialize(){
        var manual=new TridentFly();
        var auto=new ElytraBounce();
        manual.other=auto;
        auto.other=manual;
        Modules.get().add(manual);
        Modules.get().add(auto);
    }
    @Override public String getPackage(){return "br.andrade.flight";}
}
final class TridentFly extends GhostFlight {
    TridentFly(){super(false,"trident-fly","Plane com a elytra, segure o tridente e use o botão direito para impulsionar na direção da mira.");}
}
final class ElytraBounce extends GhostFlight {
    ElytraBounce(){super(true,"elytra-bounce-ghost","Salta e abre a elytra automaticamente. Usa Correnteza e Ghost Block para ganhar velocidade.");}
}
