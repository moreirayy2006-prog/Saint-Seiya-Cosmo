package com.cosmoawakening.client.renderer;

import com.cosmoawakening.CosmoAwakening;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Desenha mestres, guerreiros e chefes: cada variante tem modelo e textura próprios. */
public class CharacterRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final Map<String, HumanoidModel<T>> models = new HashMap<>();
    private final Function<T, String> character;
    private final float size;

    public CharacterRenderer(EntityRendererProvider.Context context, List<String> characters,
                             Function<T, String> character, float size) {
        super(context, new HumanoidModel<>(context.bakeLayer(layer(characters.get(0)))), 0.5F * size);
        for (String id : characters) models.put(id, new HumanoidModel<>(context.bakeLayer(layer(id))));
        this.character = character;
        this.size = size;
    }

    public static ModelLayerLocation layer(String character) {
        return new ModelLayerLocation(new ResourceLocation(CosmoAwakening.MOD_ID, "character_" + character), "main");
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        model = models.getOrDefault(character.apply(entity), model);
        super.render(entity, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return new ResourceLocation(CosmoAwakening.MOD_ID, "textures/entity/" + character.apply(entity) + ".png");
    }

    @Override
    protected void scale(T entity, PoseStack pose, float partialTick) {
        pose.scale(size, size, size);
    }
}
