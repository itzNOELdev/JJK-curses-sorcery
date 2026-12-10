package radon.jujutsu_kaisen.client.model.entity;


import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.SkinModel;
import radon.jujutsu_kaisen.entity.sorcerer.WindowEntity;

public class WindowModel extends SkinModel<WindowEntity> {
    public static ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "window"), "main");
    public static ModelLayerLocation INNER_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "window"), "inner_armor");
    public static ModelLayerLocation OUTER_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "window"), "outer_armor");

    public WindowModel(ModelPart pRoot) {
        super(pRoot);
    }
}
