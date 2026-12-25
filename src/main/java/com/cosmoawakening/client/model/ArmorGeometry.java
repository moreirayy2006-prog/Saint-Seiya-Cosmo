package com.cosmoawakening.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** GERADO por tools/generate_assets.py. Edite as definições em tools/, não este arquivo. */
public final class ArmorGeometry {
    private ArmorGeometry() {}

    public static final String[] KEYS = {"alvorada_helmet", "alvorada_chestplate", "alvorada_leggings", "alvorada_boots", "geada_helmet", "geada_chestplate", "geada_leggings", "geada_boots", "mare_helmet", "mare_chestplate", "mare_leggings", "mare_boots", "eclipse_helmet", "eclipse_chestplate", "eclipse_leggings", "eclipse_boots", "firmamento_helmet", "firmamento_chestplate", "firmamento_leggings", "firmamento_boots"};

    public static LayerDefinition create(String key) {
        return switch (key) {
            case "alvorada_helmet" -> alvorada_helmet();
            case "alvorada_chestplate" -> alvorada_chestplate();
            case "alvorada_leggings" -> alvorada_leggings();
            case "alvorada_boots" -> alvorada_boots();
            case "geada_helmet" -> geada_helmet();
            case "geada_chestplate" -> geada_chestplate();
            case "geada_leggings" -> geada_leggings();
            case "geada_boots" -> geada_boots();
            case "mare_helmet" -> mare_helmet();
            case "mare_chestplate" -> mare_chestplate();
            case "mare_leggings" -> mare_leggings();
            case "mare_boots" -> mare_boots();
            case "eclipse_helmet" -> eclipse_helmet();
            case "eclipse_chestplate" -> eclipse_chestplate();
            case "eclipse_leggings" -> eclipse_leggings();
            case "eclipse_boots" -> eclipse_boots();
            case "firmamento_helmet" -> firmamento_helmet();
            case "firmamento_chestplate" -> firmamento_chestplate();
            case "firmamento_leggings" -> firmamento_leggings();
            case "firmamento_boots" -> firmamento_boots();
            default -> throw new IllegalArgumentException(key);
        };
    }

    public static LayerDefinition alvorada_helmet() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.75F))
                .texOffs(0, 40).addBox(-3F, -10F, -5.6F, 6, 3, 1)
                .texOffs(50, 40).addBox(-0.5F, -13F, -5.6F, 1, 3, 1)
                .texOffs(78, 26).addBox(-5.6F, -6F, -2F, 1, 4, 3)
                .texOffs(86, 26).addBox(4.6F, -6F, -2F, 1, 4, 3)
                .texOffs(0, 26).addBox(-1F, -9.6F, -3F, 2, 1, 7), PartPose.offset(0F, 0F, 0F));
        p0.addOrReplaceChild("ray_0", CubeListBuilder.create()
                .texOffs(54, 40).addBox(-0.5F, -3F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(-2F, -10F, -5F, 0.0F, 0.0F, (float) Math.toRadians(-35)));
        p0.addOrReplaceChild("ray_1", CubeListBuilder.create()
                .texOffs(58, 40).addBox(-0.5F, -3F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(2F, -10F, -5F, 0.0F, 0.0F, (float) Math.toRadians(35)));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition alvorada_chestplate() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, 0F, -2F, 8, 12, 4, new CubeDeformation(0.8F))
                .texOffs(14, 40).addBox(-1.5F, 2.5F, -3.6F, 3, 3, 1)
                .texOffs(88, 40).addBox(-4F, -0.6F, -3.4F, 8, 1, 1)
                .texOffs(108, 16).addBox(-1F, 1F, 2.4F, 2, 8, 1), PartPose.offset(0F, 0F, 0F));
        PartDefinition p3 = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-4.5F, -3.5F, -3F, 6, 4, 6)
                .texOffs(70, 34).addBox(-3F, -4.6F, -2F, 4, 1, 4)
                .texOffs(24, 16).addBox(-3F, 4F, -2F, 4, 6, 4, new CubeDeformation(0.5F))
                .texOffs(94, 26).addBox(-3.5F, 6F, -2.5F, 5, 1, 5, new CubeDeformation(0.15F)), PartPose.offset(-5F, 2F, 0F));
        p3.addOrReplaceChild("rim_0", CubeListBuilder.create()
                .texOffs(18, 26).addBox(-1.5F, -0.5F, -3F, 3, 2, 6), PartPose.offsetAndRotation(-4F, 0F, 0F, 0.0F, 0.0F, (float) Math.toRadians(14)));
        PartDefinition p5 = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1.5F, -3.5F, -3F, 6, 4, 6)
                .texOffs(86, 34).addBox(-1F, -4.6F, -2F, 4, 1, 4)
                .texOffs(40, 16).addBox(-1F, 4F, -2F, 4, 6, 4, new CubeDeformation(0.5F))
                .texOffs(0, 34).addBox(-1.5F, 6F, -2.5F, 5, 1, 5, new CubeDeformation(0.15F)), PartPose.offset(5F, 2F, 0F));
        p5.addOrReplaceChild("rim_m_0", CubeListBuilder.create()
                .texOffs(36, 26).addBox(-1.5F, -0.5F, -3F, 3, 2, 6), PartPose.offsetAndRotation(4F, 0F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-14)));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition alvorada_leggings() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(54, 26).addBox(-4F, 9F, -2F, 8, 3, 4, new CubeDeformation(0.65F))
                .texOffs(60, 34).addBox(-2F, 11F, -3.4F, 4, 5, 1)
                .texOffs(82, 40).addBox(-1F, 12F, -3.8F, 2, 2, 1)
                .texOffs(102, 34).addBox(-3F, 11F, 2.4F, 6, 4, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(22, 40).addBox(-1.5F, 4.5F, -3.4F, 3, 3, 1)
                .texOffs(88, 16).addBox(-2.8F, 0F, -2F, 1, 5, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(30, 40).addBox(-1.5F, 4.5F, -3.4F, 3, 3, 1)
                .texOffs(98, 16).addBox(1.8F, 0F, -2F, 1, 5, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition alvorada_boots() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(56, 16).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(62, 40).addBox(-2F, 10F, -3.6F, 4, 2, 1)
                .texOffs(20, 34).addBox(-2.5F, 8F, -2.5F, 5, 1, 5, new CubeDeformation(0.45F))
                .texOffs(38, 40).addBox(-1F, 6.5F, -3.4F, 2, 3, 1), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(72, 40).addBox(-2F, 10F, -3.6F, 4, 2, 1)
                .texOffs(40, 34).addBox(-2.5F, 8F, -2.5F, 5, 1, 5, new CubeDeformation(0.45F))
                .texOffs(44, 40).addBox(-1F, 6.5F, -3.4F, 2, 3, 1), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition geada_helmet() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.75F))
                .texOffs(36, 39).addBox(-5F, -6.4F, -5.2F, 10, 1, 1)
                .texOffs(108, 0).addBox(-5.2F, -6.4F, -4F, 1, 1, 8)
                .texOffs(0, 16).addBox(4.2F, -6.4F, -4F, 1, 1, 8), PartPose.offset(0F, 0F, 0F));
        p0.addOrReplaceChild("horn_0", CubeListBuilder.create()
                .texOffs(112, 25).addBox(-1F, -5F, -1F, 2, 5, 2)
                .texOffs(66, 33).addBox(-0.5F, -8F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(-3.5F, -7F, 0F, (float) Math.toRadians(-40), 0.0F, (float) Math.toRadians(-25)));
        p0.addOrReplaceChild("horn_m_1", CubeListBuilder.create()
                .texOffs(120, 25).addBox(-1F, -5F, -1F, 2, 5, 2)
                .texOffs(70, 33).addBox(-0.5F, -8F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(3.5F, -7F, 0F, (float) Math.toRadians(-40), 0.0F, (float) Math.toRadians(25)));
        p0.addOrReplaceChild("gem_2", CubeListBuilder.create()
                .texOffs(0, 39).addBox(-1F, -2F, -0.5F, 2, 2, 1), PartPose.offsetAndRotation(0F, -8F, -4.8F, 0.0F, 0.0F, (float) Math.toRadians(45)));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition geada_chestplate() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, 0F, -2F, 8, 12, 4, new CubeDeformation(0.8F))
                .texOffs(82, 33).addBox(-5F, -1F, -3.4F, 10, 2, 1)
                .texOffs(104, 33).addBox(-5F, -1F, 2.4F, 10, 2, 1)
                .texOffs(24, 33).addBox(-2F, 3F, 2.4F, 4, 5, 1), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("gem_0", CubeListBuilder.create()
                .texOffs(6, 39).addBox(-1F, -1F, -0.5F, 2, 2, 1), PartPose.offsetAndRotation(0F, 4.5F, -3.2F, 0.0F, 0.0F, (float) Math.toRadians(45)));
        PartDefinition p4 = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(50, 16).addBox(-4F, -3F, -2.5F, 5, 3, 5)
                .texOffs(14, 25).addBox(-3.5F, -0.4F, -3F, 5, 1, 6)
                .texOffs(90, 16).addBox(-3F, 6F, -2F, 4, 4, 4, new CubeDeformation(0.6F))
                .texOffs(42, 33).addBox(-4.8F, 7F, -1F, 1, 2, 2), PartPose.offset(-5F, 2F, 0F));
        p4.addOrReplaceChild("shard_0", CubeListBuilder.create()
                .texOffs(34, 33).addBox(-0.5F, -4F, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(-3F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-35)));
        p4.addOrReplaceChild("shard_1", CubeListBuilder.create()
                .texOffs(74, 33).addBox(-0.5F, -3F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(-1F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-10)));
        PartDefinition p7 = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(70, 16).addBox(-1F, -3F, -2.5F, 5, 3, 5)
                .texOffs(36, 25).addBox(-1.5F, -0.4F, -3F, 5, 1, 6)
                .texOffs(106, 16).addBox(-1F, 6F, -2F, 4, 4, 4, new CubeDeformation(0.6F))
                .texOffs(48, 33).addBox(3.8F, 7F, -1F, 1, 2, 2), PartPose.offset(5F, 2F, 0F));
        p7.addOrReplaceChild("shard_m_0", CubeListBuilder.create()
                .texOffs(38, 33).addBox(-0.5F, -4F, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(3F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(35)));
        p7.addOrReplaceChild("shard_m_1", CubeListBuilder.create()
                .texOffs(78, 33).addBox(-0.5F, -3F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(1F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(10)));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition geada_leggings() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 33).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.7F))
                .texOffs(0, 25).addBox(-3F, 11F, -3.3F, 6, 7, 1)
                .texOffs(58, 39).addBox(-3F, 17F, -3.5F, 6, 1, 1)
                .texOffs(98, 25).addBox(-3F, 11F, 2.3F, 6, 6, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(54, 33).addBox(-1F, 4F, -3.4F, 2, 3, 1)
                .texOffs(88, 0).addBox(-2.8F, 0F, -2F, 1, 6, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(60, 33).addBox(-1F, 4F, -3.4F, 2, 3, 1)
                .texOffs(98, 0).addBox(1.8F, 0F, -2F, 1, 6, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition geada_boots() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(18, 16).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(58, 25).addBox(-2.5F, 7F, -2.5F, 5, 2, 5, new CubeDeformation(0.5F))
                .texOffs(12, 39).addBox(-1.5F, 10F, -4.4F, 1, 1, 2)
                .texOffs(18, 39).addBox(0.5F, 10F, -4.4F, 1, 1, 2), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(34, 16).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(78, 25).addBox(-2.5F, 7F, -2.5F, 5, 2, 5, new CubeDeformation(0.5F))
                .texOffs(24, 39).addBox(0.5F, 10F, -4.4F, 1, 1, 2)
                .texOffs(30, 39).addBox(-1.5F, 10F, -4.4F, 1, 1, 2), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition mare_helmet() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.75F))
                .texOffs(0, 16).addBox(-0.5F, -11.8F, -4F, 1, 3, 7)
                .texOffs(82, 26).addBox(-0.5F, -10F, 3F, 1, 4, 3)
                .texOffs(90, 40).addBox(-5F, -5.4F, -5F, 10, 1, 1), PartPose.offset(0F, 0F, 0F));
        p0.addOrReplaceChild("fin_0", CubeListBuilder.create()
                .texOffs(80, 16).addBox(-0.5F, -3F, -1F, 1, 5, 4)
                .texOffs(20, 40).addBox(-0.5F, -5F, 1F, 1, 2, 2), PartPose.offsetAndRotation(-4.8F, -4F, 0F, 0.0F, (float) Math.toRadians(-28), 0.0F));
        p0.addOrReplaceChild("fin_m_1", CubeListBuilder.create()
                .texOffs(90, 16).addBox(-0.5F, -3F, -1F, 1, 5, 4)
                .texOffs(26, 40).addBox(-0.5F, -5F, 1F, 1, 2, 2), PartPose.offsetAndRotation(4.8F, -4F, 0F, 0.0F, (float) Math.toRadians(28), 0.0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition mare_chestplate() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, 0F, -2F, 8, 12, 4, new CubeDeformation(0.8F))
                .texOffs(84, 40).addBox(-1F, 0.6F, -3.6F, 2, 2, 1)
                .texOffs(0, 45).addBox(-4F, 5F, -3.4F, 8, 1, 1)
                .texOffs(18, 45).addBox(-4F, 8F, -3.4F, 8, 1, 1)
                .texOffs(108, 0).addBox(-0.5F, 0F, 2.5F, 1, 9, 2)
                .texOffs(16, 40).addBox(-0.5F, 2F, 4.4F, 1, 4, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-6F, -3.4F, -3F, 7, 2, 6)
                .texOffs(90, 26).addBox(-5F, -1.4F, -2.5F, 5, 1, 5)
                .texOffs(102, 34).addBox(-3F, -4.4F, -2F, 4, 1, 4)
                .texOffs(16, 16).addBox(-3F, 4F, -2F, 4, 6, 4, new CubeDeformation(0.5F))
                .texOffs(100, 16).addBox(-4.6F, 4F, 0F, 1, 6, 3)
                .texOffs(32, 40).addBox(-4.6F, 6F, 3F, 1, 3, 1), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(26, 26).addBox(-1F, -3.4F, -3F, 7, 2, 6)
                .texOffs(0, 34).addBox(0F, -1.4F, -2.5F, 5, 1, 5)
                .texOffs(0, 40).addBox(-1F, -4.4F, -2F, 4, 1, 4)
                .texOffs(32, 16).addBox(-1F, 4F, -2F, 4, 6, 4, new CubeDeformation(0.5F))
                .texOffs(108, 16).addBox(3.6F, 4F, 0F, 1, 6, 3)
                .texOffs(36, 40).addBox(3.6F, 6F, 3F, 1, 3, 1), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition mare_leggings() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(58, 26).addBox(-4F, 9F, -2F, 8, 3, 4, new CubeDeformation(0.65F))
                .texOffs(78, 34).addBox(-4F, 11F, -3.4F, 2, 5, 1)
                .texOffs(52, 26).addBox(-1F, 11F, -3.4F, 2, 7, 1)
                .texOffs(84, 34).addBox(2F, 11F, -3.4F, 2, 5, 1)
                .texOffs(60, 34).addBox(-4F, 11F, 2.4F, 8, 5, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(68, 40).addBox(-1.5F, 4.5F, -3.4F, 3, 2, 1)
                .texOffs(88, 0).addBox(-2.8F, 0F, -2F, 1, 7, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(76, 40).addBox(-1.5F, 4.5F, -3.4F, 3, 2, 1)
                .texOffs(98, 0).addBox(1.8F, 0F, -2F, 1, 7, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition mare_boots() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(40, 40).addBox(-2.5F, 11F, -4.6F, 5, 1, 2)
                .texOffs(90, 34).addBox(-3.8F, 7F, -0.5F, 1, 4, 2)
                .texOffs(20, 34).addBox(-2.5F, 7.5F, -2.5F, 5, 1, 5, new CubeDeformation(0.45F)), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(64, 16).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(54, 40).addBox(-2.5F, 11F, -4.6F, 5, 1, 2)
                .texOffs(96, 34).addBox(2.8F, 7F, -0.5F, 1, 4, 2)
                .texOffs(40, 34).addBox(-2.5F, 7.5F, -2.5F, 5, 1, 5, new CubeDeformation(0.45F)), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition eclipse_helmet() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.75F))
                .texOffs(82, 29).addBox(-5.2F, -9F, -3F, 1, 5, 2)
                .texOffs(88, 29).addBox(4.2F, -9F, -3F, 1, 5, 2)
                .texOffs(52, 37).addBox(-1F, -9.6F, -4.6F, 2, 2, 1), PartPose.offset(0F, 0F, 0F));
        p0.addOrReplaceChild("halo_0", CubeListBuilder.create()
                .texOffs(64, 37).addBox(-5F, -5F, 0F, 10, 1, 1)
                .texOffs(86, 37).addBox(-5F, 4F, 0F, 10, 1, 1)
                .texOffs(120, 17).addBox(-5F, -4F, 0F, 1, 8, 1)
                .texOffs(124, 17).addBox(4F, -4F, 0F, 1, 8, 1), PartPose.offsetAndRotation(0F, -6F, 6F, 0.0F, 0.0F, (float) Math.toRadians(45)));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition eclipse_chestplate() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-4F, 0F, -2F, 8, 12, 4, new CubeDeformation(0.8F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("sash_0", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-0.5F, -6F, 0F, 1, 12, 1), PartPose.offsetAndRotation(0F, 5F, -3.4F, 0.0F, 0.0F, (float) Math.toRadians(38)));
        p2.addOrReplaceChild("cape_1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, 0F, 0F, 8, 16, 1)
                .texOffs(108, 37).addBox(-4F, 15F, 0.2F, 8, 1, 1), PartPose.offsetAndRotation(0F, 0F, 3F, (float) Math.toRadians(8), 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-4F, -3F, -2.5F, 5, 3, 5)
                .texOffs(64, 29).addBox(-4.4F, -1F, -3F, 3, 1, 6)
                .texOffs(56, 17).addBox(-3F, 4F, -2F, 4, 6, 4, new CubeDeformation(0.5F))
                .texOffs(20, 37).addBox(-3.6F, 9F, -2.6F, 1, 4, 1)
                .texOffs(24, 37).addBox(-3.6F, 9F, 1.6F, 1, 4, 1), PartPose.offset(-5F, 2F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-1F, -4.5F, -3.5F, 6, 5, 7)
                .texOffs(44, 29).addBox(0F, -5.5F, -3F, 4, 1, 6)
                .texOffs(72, 17).addBox(-1F, 4F, -2F, 4, 6, 4, new CubeDeformation(0.5F))
                .texOffs(28, 37).addBox(2.6F, 9F, -2.6F, 1, 4, 1)
                .texOffs(32, 37).addBox(2.6F, 9F, 1.6F, 1, 4, 1), PartPose.offset(5F, 2F, 0F));
        p6.addOrReplaceChild("spike_0", CubeListBuilder.create()
                .texOffs(94, 29).addBox(-0.5F, -5F, -1F, 1, 5, 2), PartPose.offsetAndRotation(3.5F, -5F, 0F, 0.0F, 0.0F, (float) Math.toRadians(24)));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition eclipse_leggings() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(20, 29).addBox(-4F, 9F, -2F, 8, 3, 4, new CubeDeformation(0.65F))
                .texOffs(46, 17).addBox(-2F, 11F, -3.4F, 4, 10, 1)
                .texOffs(0, 43).addBox(-2F, 20F, -3.6F, 4, 1, 1)
                .texOffs(58, 37).addBox(-1F, 9.5F, -3.8F, 2, 2, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(100, 29).addBox(-0.5F, 2F, -3.2F, 1, 6, 1)
                .texOffs(26, 17).addBox(-2.8F, 0F, -2F, 1, 8, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(104, 29).addBox(-0.5F, 2F, -3.2F, 1, 6, 1)
                .texOffs(36, 17).addBox(1.8F, 0F, -2F, 1, 8, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition eclipse_boots() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(88, 17).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(36, 37).addBox(-1F, 10F, -4.6F, 2, 2, 2)
                .texOffs(10, 43).addBox(-0.5F, 10.5F, -5.4F, 1, 1, 1)
                .texOffs(108, 29).addBox(-2.5F, 7F, -2.5F, 5, 1, 5, new CubeDeformation(0.45F)), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(104, 17).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(44, 37).addBox(-1F, 10F, -4.6F, 2, 2, 2)
                .texOffs(14, 43).addBox(-0.5F, 10.5F, -5.4F, 1, 1, 1)
                .texOffs(0, 37).addBox(-2.5F, 7F, -2.5F, 5, 1, 5, new CubeDeformation(0.45F)), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition firmamento_helmet() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.75F))
                .texOffs(82, 40).addBox(-4.5F, -7F, -5.4F, 9, 1, 1)
                .texOffs(24, 26).addBox(-0.5F, -15F, -4.4F, 1, 7, 1)
                .texOffs(16, 45).addBox(-2.5F, -13F, -4.4F, 5, 1, 1)
                .texOffs(58, 40).addBox(-1F, -13.5F, -4.9F, 2, 2, 1)
                .texOffs(60, 34).addBox(-5.4F, -4F, -4.6F, 1, 4, 2)
                .texOffs(66, 34).addBox(4.4F, -4F, -4.6F, 1, 4, 2), PartPose.offset(0F, 0F, 0F));
        p0.addOrReplaceChild("crest_0", CubeListBuilder.create()
                .texOffs(68, 16).addBox(-0.5F, -3F, -1F, 1, 3, 6), PartPose.offsetAndRotation(0F, -8.6F, 1F, (float) Math.toRadians(-22), 0.0F, 0.0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition firmamento_chestplate() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, 0F, -2F, 8, 12, 4, new CubeDeformation(0.8F))
                .texOffs(84, 34).addBox(-0.5F, 2F, -3.6F, 1, 5, 1)
                .texOffs(28, 45).addBox(-2.5F, 4F, -3.7F, 5, 1, 1)
                .texOffs(42, 40).addBox(-8.5F, -4F, 1F, 2, 2, 2)
                .texOffs(50, 40).addBox(6.5F, -4F, 1F, 2, 2, 2)
                .texOffs(0, 40).addBox(-2F, 1F, 2.4F, 4, 4, 1), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("orbit_0", CubeListBuilder.create()
                .texOffs(102, 40).addBox(-6F, 0F, 0F, 7, 1, 1)
                .texOffs(26, 40).addBox(-7F, -0.5F, -0.5F, 2, 2, 2), PartPose.offsetAndRotation(-3F, 3F, 3F, 0.0F, 0.0F, (float) Math.toRadians(-35)));
        p2.addOrReplaceChild("orbit_m_1", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-1F, 0F, 0F, 7, 1, 1)
                .texOffs(34, 40).addBox(5F, -0.5F, -0.5F, 2, 2, 2), PartPose.offsetAndRotation(3F, 3F, 3F, 0.0F, 0.0F, (float) Math.toRadians(35)));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(98, 16).addBox(-4.5F, -3F, -3F, 6, 2, 6)
                .texOffs(52, 26).addBox(-5.5F, -1.4F, -2.5F, 5, 2, 5)
                .texOffs(88, 34).addBox(-3.5F, -4F, -2F, 4, 1, 4)
                .texOffs(106, 0).addBox(-3F, 4F, -2F, 4, 6, 4, new CubeDeformation(0.5F))
                .texOffs(72, 34).addBox(-4.2F, 5F, -1F, 1, 4, 2)
                .texOffs(92, 26).addBox(-3.5F, 9F, -2.5F, 5, 1, 5, new CubeDeformation(0.15F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-1.5F, -3F, -3F, 6, 2, 6)
                .texOffs(72, 26).addBox(0.5F, -1.4F, -2.5F, 5, 2, 5)
                .texOffs(104, 34).addBox(-0.5F, -4F, -2F, 4, 1, 4)
                .texOffs(0, 16).addBox(-1F, 4F, -2F, 4, 6, 4, new CubeDeformation(0.5F))
                .texOffs(78, 34).addBox(3.2F, 5F, -1F, 1, 4, 2)
                .texOffs(0, 34).addBox(-1.5F, 9F, -2.5F, 5, 1, 5, new CubeDeformation(0.15F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition firmamento_leggings() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(28, 26).addBox(-4F, 9F, -2F, 8, 3, 4, new CubeDeformation(0.65F))
                .texOffs(82, 16).addBox(-4F, 11F, -3.4F, 3, 8, 1)
                .texOffs(90, 16).addBox(1F, 11F, -3.4F, 3, 8, 1)
                .texOffs(88, 0).addBox(-4F, 11F, 2.4F, 8, 9, 1)
                .texOffs(64, 40).addBox(-1F, 9.5F, -3.9F, 2, 2, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(70, 40).addBox(-1F, 5F, -3.4F, 2, 2, 1)
                .texOffs(16, 16).addBox(-2.8F, 0F, -2F, 1, 6, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2F, 0F, -2F, 4, 9, 4, new CubeDeformation(0.55F))
                .texOffs(76, 40).addBox(-1F, 5F, -3.4F, 2, 2, 1)
                .texOffs(26, 16).addBox(1.8F, 0F, -2F, 1, 6, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition firmamento_boots() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(10, 40).addBox(-1.5F, 6.5F, -3.6F, 3, 4, 1)
                .texOffs(60, 45).addBox(-0.5F, 7.5F, -4F, 1, 1, 1)
                .texOffs(40, 45).addBox(-2F, 10.5F, -3.6F, 4, 1, 1)
                .texOffs(20, 34).addBox(-2.5F, 7F, -2.5F, 5, 1, 5, new CubeDeformation(0.45F)), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(52, 16).addBox(-2F, 7F, -2F, 4, 5, 4, new CubeDeformation(0.85F))
                .texOffs(18, 40).addBox(-1.5F, 6.5F, -3.6F, 3, 4, 1)
                .texOffs(64, 45).addBox(-0.5F, 7.5F, -4F, 1, 1, 1)
                .texOffs(50, 45).addBox(-2F, 10.5F, -3.6F, 4, 1, 1)
                .texOffs(40, 34).addBox(-2.5F, 7F, -2.5F, 5, 1, 5, new CubeDeformation(0.45F)), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
