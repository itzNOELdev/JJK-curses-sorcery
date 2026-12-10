package radon.jujutsu_kaisen.client.model.entity;


import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.model.SkinModel;
import radon.jujutsu_kaisen.entity.sorcerer.YutaOkkotsuEntity;

public class YutaOkkotsuModel extends SkinModel<YutaOkkotsuEntity> {
    public static ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "yuta_okkotsu"), "main");
    public static ModelLayerLocation INNER_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "yuta_okkotsu"), "inner_armor");
    public static ModelLayerLocation OUTER_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "yuta_okkotsu"), "outer_armor");

    public YutaOkkotsuModel(ModelPart pRoot) {
        super(pRoot);
    }
}
