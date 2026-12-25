package com.cosmoawakening.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** GERADO por tools/generate_assets.py. Edite as definições em tools/, não este arquivo. */
public final class CharacterGeometry {
    private CharacterGeometry() {}

    public static final String[] KEYS = {"bento", "yrsa", "anselmo", "celeste", "ilan", "renegado", "sentinela", "guardiao", "sombra", "vigia", "varek", "hrolf", "nerida", "remador", "aster"};

    public static LayerDefinition create(String key) {
        return switch (key) {
            case "bento" -> bento();
            case "yrsa" -> yrsa();
            case "anselmo" -> anselmo();
            case "celeste" -> celeste();
            case "ilan" -> ilan();
            case "renegado" -> renegado();
            case "sentinela" -> sentinela();
            case "guardiao" -> guardiao();
            case "sombra" -> sombra();
            case "vigia" -> vigia();
            case "varek" -> varek();
            case "hrolf" -> hrolf();
            case "nerida" -> nerida();
            case "remador" -> remador();
            case "aster" -> aster();
            default -> throw new IllegalArgumentException(key);
        };
    }

    public static LayerDefinition bento() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(0, 32).addBox(-3F, -2.4F, -4.9F, 6, 3, 1, new CubeDeformation(0.05F))
                .texOffs(14, 32).addBox(-2F, 0.4F, -4.8F, 4, 2, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(92, 16).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("tabard_0", CubeListBuilder.create()
                .texOffs(64, 16).addBox(-3F, 0F, -0.5F, 6, 6, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p2.addOrReplaceChild("tail_1", CubeListBuilder.create()
                .texOffs(78, 16).addBox(-3F, 0F, -0.5F, 6, 6, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(32, 16).addBox(-3F, 4F, -2F, 4, 4, 4, new CubeDeformation(0.3F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(48, 16).addBox(-1F, 4F, -2F, 4, 4, 4, new CubeDeformation(0.3F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition yrsa() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(48, 17).addBox(-4F, -5F, 3.2F, 8, 11, 2, new CubeDeformation(0.1F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(0, 33).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F))
                .texOffs(68, 17).addBox(-5F, -0.8F, -3F, 10, 3, 6, new CubeDeformation(0.1F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0F, 0F, 9, 16, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(8), 0.0F, 0.0F));
        p2.addOrReplaceChild("tabard_1", CubeListBuilder.create()
                .texOffs(100, 17).addBox(-3F, 0F, -0.5F, 6, 7, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p2.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(114, 17).addBox(-3F, 0F, -0.5F, 6, 7, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-3F, -2F, -2F, 4, 12, 4), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-1F, -2F, -2F, 4, 12, 4), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 17).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(32, 17).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition anselmo() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(28, 16).addBox(-4F, -7F, -4F, 8, 1, 8, new CubeDeformation(0.62F))
                .texOffs(108, 16).addBox(-1F, -7.5F, -5F, 2, 2, 1, new CubeDeformation(0.05F))
                .texOffs(84, 16).addBox(-3F, -2.4F, -4.9F, 6, 3, 1, new CubeDeformation(0.05F))
                .texOffs(98, 16).addBox(-2F, 0.4F, -4.8F, 4, 2, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(60, 16).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("tabard_0", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3F, 0F, -0.5F, 6, 9, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p2.addOrReplaceChild("tail_1", CubeListBuilder.create()
                .texOffs(14, 16).addBox(-3F, 0F, -0.5F, 6, 9, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-3F, -2F, -2F, 4, 12, 4), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-1F, -2F, -2F, 4, 12, 4), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition celeste() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4F, -8F, -4F, 8, 8, 8), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.9F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(104, 19).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F))
                .texOffs(76, 19).addBox(-4.5F, -0.5F, -2.5F, 9, 3, 5, new CubeDeformation(0.2F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0F, 0F, 9, 18, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(8), 0.0F, 0.0F));
        p2.addOrReplaceChild("tabard_1", CubeListBuilder.create()
                .texOffs(48, 19).addBox(-3F, 0F, -0.5F, 6, 9, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p2.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(62, 19).addBox(-3F, 0F, -0.5F, 6, 9, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-3F, -2F, -2F, 4, 12, 4), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-1F, -2F, -2F, 4, 12, 4), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 19).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(32, 19).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition ilan() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8), PartPose.offset(0F, 0F, 0F));
        p0.addOrReplaceChild("tuft0_0", CubeListBuilder.create()
                .texOffs(96, 16).addBox(-1F, -3F, -1F, 2, 3, 2), PartPose.offsetAndRotation(-3F, -8F, -2F, (float) Math.toRadians(-10), 0.0F, (float) Math.toRadians(-18)));
        p0.addOrReplaceChild("tuft1_1", CubeListBuilder.create()
                .texOffs(104, 16).addBox(-1F, -3F, -1F, 2, 3, 2), PartPose.offsetAndRotation(0F, -8F, -1F, (float) Math.toRadians(-10), 0.0F, (float) Math.toRadians(6)));
        p0.addOrReplaceChild("tuft2_2", CubeListBuilder.create()
                .texOffs(112, 16).addBox(-1F, -3F, -1F, 2, 3, 2), PartPose.offsetAndRotation(2F, -8F, 1F, (float) Math.toRadians(-10), 0.0F, (float) Math.toRadians(22)));
        p0.addOrReplaceChild("tuft3_3", CubeListBuilder.create()
                .texOffs(120, 16).addBox(-1F, -3F, -1F, 2, 3, 2), PartPose.offsetAndRotation(-2F, -8F, 2F, (float) Math.toRadians(-10), 0.0F, (float) Math.toRadians(-8)));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(72, 16).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p6.addOrReplaceChild("scarf_0", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-1.5F, 0F, 0F, 3, 11, 1), PartPose.offsetAndRotation(2F, 0.5F, 2.5F, (float) Math.toRadians(22), (float) Math.toRadians(-8), 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(40, 16).addBox(-3F, 5F, -2F, 4, 4, 4, new CubeDeformation(0.3F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(56, 16).addBox(-1F, 5F, -2F, 4, 4, 4, new CubeDeformation(0.3F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition renegado() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(32, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.2F))
                .texOffs(70, 16).addBox(-4F, -7F, -4F, 8, 1, 8, new CubeDeformation(0.6F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(0, 32).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("strap_0", CubeListBuilder.create()
                .texOffs(64, 16).addBox(-0.5F, 0F, -0.2F, 2, 13, 1), PartPose.offsetAndRotation(0F, 0F, -2.3F, 0.0F, 0.0F, (float) Math.toRadians(33)));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(102, 16).addBox(-3.5F, -3.2F, -2.5F, 5, 4, 5, new CubeDeformation(0.1F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1F, -2F, -2F, 4, 12, 4), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition sentinela() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(52, 16).addBox(-4.5F, -6.2F, -4.5F, 9, 2, 9, new CubeDeformation(0.2F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.6F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(0, 32).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-4.5F, 0F, 0F, 9, 13, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(8), 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(88, 16).addBox(-4F, -3F, -2.5F, 5, 3, 5, new CubeDeformation(0.35F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(108, 16).addBox(-1F, -3F, -2.5F, 5, 3, 5, new CubeDeformation(0.35F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition guardiao() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(32, 16).addBox(-0.5F, -11F, -4.5F, 1, 3, 9, new CubeDeformation(0.05F)), PartPose.offset(0F, 0F, 0F));
        p0.addOrReplaceChild("fin0_0", CubeListBuilder.create()
                .texOffs(92, 16).addBox(-0.5F, -4F, -1F, 1, 5, 3), PartPose.offsetAndRotation(-4.6F, -5F, 0F, 0.0F, (float) Math.toRadians(-25), (float) Math.toRadians(-18)));
        p0.addOrReplaceChild("fin2_1", CubeListBuilder.create()
                .texOffs(100, 16).addBox(-0.5F, -4F, -1F, 1, 5, 3), PartPose.offsetAndRotation(4.6F, -5F, 0F, 0.0F, (float) Math.toRadians(25), (float) Math.toRadians(18)));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.6F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(0, 32).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(52, 16).addBox(-3.5F, -3.2F, -2.5F, 5, 3, 5, new CubeDeformation(0.15F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(72, 16).addBox(-1.5F, -3.2F, -2.5F, 5, 3, 5, new CubeDeformation(0.15F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition sombra() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4F, -8F, -4F, 8, 8, 8), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.9F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(16, 36).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F))
                .texOffs(76, 20).addBox(-4.5F, -0.5F, -2.5F, 9, 3, 5, new CubeDeformation(0.2F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0F, 0F, 9, 19, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(12), 0.0F, 0.0F));
        p2.addOrReplaceChild("tabard_1", CubeListBuilder.create()
                .texOffs(48, 20).addBox(-3F, 0F, -0.5F, 6, 8, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p2.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(62, 20).addBox(-3F, 0F, -0.5F, 6, 8, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(104, 20).addBox(-3F, 6F, -2F, 4, 3, 4, new CubeDeformation(0.15F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(0, 36).addBox(-1F, 6F, -2F, 4, 3, 4, new CubeDeformation(0.15F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(32, 20).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition vigia() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(32, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.2F))
                .texOffs(92, 16).addBox(-4F, -7F, -4F, 8, 1, 8, new CubeDeformation(0.62F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(36, 32).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("tabard_0", CubeListBuilder.create()
                .texOffs(64, 16).addBox(-3F, 0F, -0.5F, 6, 9, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p2.addOrReplaceChild("tail_1", CubeListBuilder.create()
                .texOffs(78, 16).addBox(-3F, 0F, -0.5F, 6, 9, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(0, 32).addBox(-2.5F, -3.2F, -2.5F, 4, 2, 5, new CubeDeformation(0.15F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(18, 32).addBox(-1.5F, -3.2F, -2.5F, 4, 2, 5, new CubeDeformation(0.15F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition varek() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(48, 19).addBox(-0.5F, -12F, -3.5F, 1, 4, 7, new CubeDeformation(0.05F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p1 = p0.addOrReplaceChild("horn_0", CubeListBuilder.create()
                .texOffs(68, 35).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(-3.5F, -7F, -1F, 0.0F, 0.0F, (float) Math.toRadians(-55)));
        p1.addOrReplaceChild("tip_0", CubeListBuilder.create()
                .texOffs(100, 35).addBox(-0.5F, -3F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0F, -4F, 0F, 0.0F, 0.0F, (float) Math.toRadians(38.5)));
        PartDefinition p3 = p0.addOrReplaceChild("horn_m_1", CubeListBuilder.create()
                .texOffs(76, 35).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(3.5F, -7F, -1F, 0.0F, 0.0F, (float) Math.toRadians(55)));
        p3.addOrReplaceChild("tip_m_0", CubeListBuilder.create()
                .texOffs(104, 35).addBox(-0.5F, -3F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0F, -4F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-38.5)));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(44, 35).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p6.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0F, 0F, 9, 18, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(12), 0.0F, 0.0F));
        p6.addOrReplaceChild("tabard_1", CubeListBuilder.create()
                .texOffs(16, 35).addBox(-3F, 0F, -0.5F, 6, 8, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p6.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(30, 35).addBox(-3F, 0F, -0.5F, 6, 8, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        PartDefinition p10 = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(64, 19).addBox(-4.5F, -3.2F, -2.5F, 6, 4, 5, new CubeDeformation(0.15F))
                .texOffs(108, 19).addBox(-3F, 5F, -2F, 4, 5, 4, new CubeDeformation(0.35F)), PartPose.offset(-5F, 2F, 0F));
        p10.addOrReplaceChild("spike_0", CubeListBuilder.create()
                .texOffs(84, 35).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(-3.5F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-38)));
        PartDefinition p12 = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(86, 19).addBox(-1.5F, -3.2F, -2.5F, 6, 4, 5, new CubeDeformation(0.15F))
                .texOffs(0, 35).addBox(-1F, 5F, -2F, 4, 5, 4, new CubeDeformation(0.35F)), PartPose.offset(5F, 2F, 0F));
        p12.addOrReplaceChild("spike_m_0", CubeListBuilder.create()
                .texOffs(92, 35).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(3.5F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(38)));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 19).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(32, 19).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition hrolf() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(48, 20).addBox(-4F, -5F, 3.2F, 8, 9, 2, new CubeDeformation(0.1F))
                .texOffs(110, 36).addBox(-3F, -2.4F, -4.9F, 6, 3, 1, new CubeDeformation(0.05F))
                .texOffs(4, 45).addBox(-2F, 0.4F, -4.8F, 4, 2, 1), PartPose.offset(0F, 0F, 0F));
        PartDefinition p1 = p0.addOrReplaceChild("horn_0", CubeListBuilder.create()
                .texOffs(54, 36).addBox(-1F, -7F, -1F, 2, 7, 2), PartPose.offsetAndRotation(-3.5F, -7F, -1F, (float) Math.toRadians(-12), 0.0F, (float) Math.toRadians(-45)));
        p1.addOrReplaceChild("tip_0", CubeListBuilder.create()
                .texOffs(124, 36).addBox(-0.5F, -3F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0F, -7F, 0F, 0.0F, 0.0F, (float) Math.toRadians(31.499999999999996)));
        PartDefinition p3 = p0.addOrReplaceChild("horn_m_1", CubeListBuilder.create()
                .texOffs(62, 36).addBox(-1F, -7F, -1F, 2, 7, 2), PartPose.offsetAndRotation(3.5F, -7F, -1F, (float) Math.toRadians(-12), 0.0F, (float) Math.toRadians(45)));
        p3.addOrReplaceChild("tip_m_0", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-0.5F, -3F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0F, -7F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-31.499999999999996)));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(70, 36).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F))
                .texOffs(68, 20).addBox(-5F, -0.8F, -3F, 10, 3, 6, new CubeDeformation(0.1F)), PartPose.offset(0F, 0F, 0F));
        p6.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0F, 0F, 9, 19, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(9), 0.0F, 0.0F));
        PartDefinition p8 = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(100, 20).addBox(-4.5F, -3.2F, -2.5F, 6, 4, 5, new CubeDeformation(0.15F))
                .texOffs(22, 36).addBox(-3F, 5F, -2F, 4, 5, 4, new CubeDeformation(0.35F)), PartPose.offset(-5F, 2F, 0F));
        p8.addOrReplaceChild("spike_0", CubeListBuilder.create()
                .texOffs(94, 36).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(-3.5F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-30)));
        PartDefinition p10 = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(0, 36).addBox(-1.5F, -3.2F, -2.5F, 6, 4, 5, new CubeDeformation(0.15F))
                .texOffs(38, 36).addBox(-1F, 5F, -2F, 4, 5, 4, new CubeDeformation(0.35F)), PartPose.offset(5F, 2F, 0F));
        p10.addOrReplaceChild("spike_m_0", CubeListBuilder.create()
                .texOffs(102, 36).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(3.5F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(30)));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(32, 20).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition nerida() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(108, 0).addBox(-4F, -5F, 3.2F, 8, 14, 2, new CubeDeformation(0.1F))
                .texOffs(92, 19).addBox(-4F, -7F, -4F, 8, 1, 8, new CubeDeformation(0.62F))
                .texOffs(110, 35).addBox(-1F, -7.5F, -5F, 2, 2, 1, new CubeDeformation(0.05F)), PartPose.offset(0F, 0F, 0F));
        p0.addOrReplaceChild("spine0_0", CubeListBuilder.create()
                .texOffs(98, 35).addBox(-0.5F, -4F, -1F, 1, 4, 2), PartPose.offsetAndRotation(-3F, -8F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-20)));
        p0.addOrReplaceChild("spine1_1", CubeListBuilder.create()
                .texOffs(40, 35).addBox(-0.5F, -6F, -1F, 1, 6, 2), PartPose.offsetAndRotation(0F, -8F, 0F, 0.0F, 0.0F, 0.0F));
        p0.addOrReplaceChild("spine2_2", CubeListBuilder.create()
                .texOffs(104, 35).addBox(-0.5F, -4F, -1F, 1, 4, 2), PartPose.offsetAndRotation(3F, -8F, 0F, 0.0F, 0.0F, (float) Math.toRadians(20)));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p5 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(58, 35).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p5.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0F, 0F, 9, 18, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(14), 0.0F, 0.0F));
        p5.addOrReplaceChild("tabard_1", CubeListBuilder.create()
                .texOffs(64, 19).addBox(-3F, 0F, -0.5F, 6, 9, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p5.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(78, 19).addBox(-3F, 0F, -0.5F, 6, 9, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        PartDefinition p9 = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(0, 35).addBox(-3.5F, -3.2F, -2.5F, 5, 3, 5, new CubeDeformation(0.15F)), PartPose.offset(-5F, 2F, 0F));
        p9.addOrReplaceChild("spike_0", CubeListBuilder.create()
                .texOffs(82, 35).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(-2.5F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-44)));
        p9.addOrReplaceChild("fin_1", CubeListBuilder.create()
                .texOffs(46, 35).addBox(-1F, 0F, -1F, 1, 6, 2), PartPose.offsetAndRotation(-3F, 4F, 0F, 0.0F, 0.0F, (float) Math.toRadians(22)));
        PartDefinition p12 = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 19).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(20, 35).addBox(-1.5F, -3.2F, -2.5F, 5, 3, 5, new CubeDeformation(0.15F)), PartPose.offset(5F, 2F, 0F));
        p12.addOrReplaceChild("spike_m_0", CubeListBuilder.create()
                .texOffs(90, 35).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(2.5F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(44)));
        p12.addOrReplaceChild("fin_m_1", CubeListBuilder.create()
                .texOffs(52, 35).addBox(0F, 0F, -1F, 1, 6, 2), PartPose.offsetAndRotation(3F, 4F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-22)));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 19).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(48, 19).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition remador() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(56, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.2F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.9F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(78, 43).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F))
                .texOffs(0, 43).addBox(-4.5F, -0.5F, -2.5F, 9, 3, 5, new CubeDeformation(0.2F))
                .texOffs(102, 43).addBox(-1.5F, 3F, -3.4F, 3, 4, 1, new CubeDeformation(0.1F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-4.5F, 0F, 0F, 9, 21, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(7), 0.0F, 0.0F));
        p2.addOrReplaceChild("tabard_1", CubeListBuilder.create()
                .texOffs(88, 27).addBox(-3F, 0F, -0.5F, 6, 10, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p2.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(102, 27).addBox(-3F, 0F, -0.5F, 6, 10, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        p2.addOrReplaceChild("oar_3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -15F, -0.5F, 1, 26, 1)
                .texOffs(68, 43).addBox(-2F, 11F, -0.5F, 4, 7, 1), PartPose.offsetAndRotation(0F, 5F, 4.2F, 0.0F, 0.0F, (float) Math.toRadians(34)));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(24, 27).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(28, 43).addBox(-3.5F, -3.2F, -2.5F, 5, 3, 5, new CubeDeformation(0.15F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(40, 27).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(48, 43).addBox(-1.5F, -3.2F, -2.5F, 5, 3, 5, new CubeDeformation(0.15F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(56, 27).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(72, 27).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition aster() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4F, -8F, -4F, 8, 8, 8)
                .texOffs(76, 21).addBox(-4F, -5F, 3.2F, 8, 8, 2, new CubeDeformation(0.1F))
                .texOffs(96, 21).addBox(-4F, -7F, -4F, 8, 1, 8, new CubeDeformation(0.62F))
                .texOffs(0, 46).addBox(-1F, -7.5F, -5F, 2, 2, 1, new CubeDeformation(0.05F))
                .texOffs(24, 46).addBox(-6F, -13F, 3F, 12, 1, 1)
                .texOffs(32, 37).addBox(-7F, -12F, 3F, 1, 8, 1)
                .texOffs(36, 37).addBox(6F, -12F, 3F, 1, 8, 1)
                .texOffs(50, 46).addBox(-6F, -4F, 3F, 1, 1, 1)
                .texOffs(54, 46).addBox(5F, -4F, 3F, 1, 1, 1)
                .texOffs(6, 46).addBox(-1F, -15F, 2.8F, 2, 2, 1)
                .texOffs(12, 46).addBox(-9F, -9F, 2.8F, 2, 2, 1)
                .texOffs(18, 46).addBox(7F, -9F, 2.8F, 2, 2, 1), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.45F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-4F, 0F, -2F, 8, 12, 4)
                .texOffs(84, 37).addBox(-4F, 9F, -2F, 8, 2, 4, new CubeDeformation(0.25F)), PartPose.offset(0F, 0F, 0F));
        p2.addOrReplaceChild("cape_0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0F, 0F, 9, 20, 1), PartPose.offsetAndRotation(0F, 0.5F, 2.4F, (float) Math.toRadians(10), 0.0F, 0.0F));
        p2.addOrReplaceChild("tabard_1", CubeListBuilder.create()
                .texOffs(48, 21).addBox(-3F, 0F, -0.5F, 6, 10, 1), PartPose.offsetAndRotation(0F, 10F, -2.4F, (float) Math.toRadians(-4), 0.0F, 0.0F));
        p2.addOrReplaceChild("tail_2", CubeListBuilder.create()
                .texOffs(62, 21).addBox(-3F, 0F, -0.5F, 6, 10, 1), PartPose.offsetAndRotation(0F, 10F, 2.4F, (float) Math.toRadians(4), 0.0F, 0.0F));
        PartDefinition p6 = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-3F, -2F, -2F, 4, 12, 4)
                .texOffs(40, 37).addBox(-4.5F, -3.2F, -2.5F, 6, 3, 5, new CubeDeformation(0.15F))
                .texOffs(0, 37).addBox(-3F, 5F, -2F, 4, 5, 4, new CubeDeformation(0.3F)), PartPose.offset(-5F, 2F, 0F));
        p6.addOrReplaceChild("spike_0", CubeListBuilder.create()
                .texOffs(108, 37).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(-3.5F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(-48)));
        PartDefinition p8 = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1F, -2F, -2F, 4, 12, 4)
                .texOffs(62, 37).addBox(-1.5F, -3.2F, -2.5F, 6, 3, 5, new CubeDeformation(0.15F))
                .texOffs(16, 37).addBox(-1F, 5F, -2F, 4, 5, 4, new CubeDeformation(0.3F)), PartPose.offset(5F, 2F, 0F));
        p8.addOrReplaceChild("spike_m_0", CubeListBuilder.create()
                .texOffs(116, 37).addBox(-1F, -4F, -1F, 2, 4, 2), PartPose.offsetAndRotation(3.5F, -3F, 0F, 0.0F, 0.0F, (float) Math.toRadians(48)));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 21).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(-1.9F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(32, 21).addBox(-2F, 0F, -2F, 4, 12, 4), PartPose.offset(1.9F, 12F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
