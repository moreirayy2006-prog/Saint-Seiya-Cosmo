package com.cosmoawakening.registry;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.content.ArmorLine;
import com.cosmoawakening.item.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,CosmoAwakening.MOD_ID);
    // Precisa vir antes de qualquer chamada a cloth(), que grava neste mapa.
    public static final Map<String, RegistryObject<Item>[]> ARMOR_SETS=new LinkedHashMap<>();
    public static final RegistryObject<Item> COSMO_SHARD=ITEMS.register("cosmo_shard",()->new CosmoShardItem(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> PEGASUS_CLOTH_TOKEN=cloth("pegasus_cloth_token","pegasus_cloth","Pégaso",2);
    public static final RegistryObject<Item> COSMO_FOCUS=ITEMS.register("cosmo_focus",()->new CosmoFocusItem(new Item.Properties().stacksTo(1).durability(128)));
    public static final RegistryObject<Item> ASTROLABE=ITEMS.register("astrolabe",()->new AstrolabeItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CHALLENGE_SEAL=ITEMS.register("challenge_seal",()->new BlockItem(ModBlocks.CHALLENGE_SEAL.get(),new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> DRAGON_CLOTH=cloth("dragon_cloth_token","dragon_cloth","Dragão",2);
    public static final RegistryObject<Item> CYGNUS_CLOTH=cloth("cygnus_cloth_token","cygnus_cloth","Cisne",2);
    public static final RegistryObject<Item> ANDROMEDA_CLOTH=cloth("andromeda_cloth_token","andromeda_cloth","Andrômeda",2);
    public static final RegistryObject<Item> PHOENIX_CLOTH=cloth("phoenix_cloth_token","phoenix_cloth","Fênix",2);
    public static final RegistryObject<Item> UNICORN_CLOTH=cloth("unicorn_cloth_token","unicorn_cloth","Unicórnio",1);
    public static final RegistryObject<Item> LIONET_CLOTH=cloth("lionet_cloth_token","lionet_cloth","Lionet",1);
    public static final RegistryObject<Item> ARIES_CLOTH=cloth("aries_cloth_token","aries_cloth","Áries",5);
    public static final RegistryObject<Item> TAURUS_CLOTH=cloth("taurus_cloth_token","taurus_cloth","Touro",5);
    public static final RegistryObject<Item> GEMINI_CLOTH=cloth("gemini_cloth_token","gemini_cloth","Gêmeos",5);
    public static final RegistryObject<Item> CANCER_CLOTH=cloth("cancer_cloth_token","cancer_cloth","Câncer",5);
    public static final RegistryObject<Item> LEO_CLOTH=cloth("leo_cloth_token","leo_cloth","Leão",5);
    public static final RegistryObject<Item> VIRGO_CLOTH=cloth("virgo_cloth_token","virgo_cloth","Virgem",5);
    public static final RegistryObject<Item> LIBRA_CLOTH=cloth("libra_cloth_token","libra_cloth","Libra",5);
    public static final RegistryObject<Item> SCORPIO_CLOTH=cloth("scorpio_cloth_token","scorpio_cloth","Escorpião",5);
    public static final RegistryObject<Item> SAGITTARIUS_CLOTH=cloth("sagittarius_cloth_token","sagittarius_cloth","Sagitário",5);
    public static final RegistryObject<Item> CAPRICORN_CLOTH=cloth("capricorn_cloth_token","capricorn_cloth","Capricórnio",5);
    public static final RegistryObject<Item> AQUARIUS_CLOTH=cloth("aquarius_cloth_token","aquarius_cloth","Aquário",5);
    public static final RegistryObject<Item> PISCES_CLOTH=cloth("pisces_cloth_token","pisces_cloth","Peixes",5);
    public static final RegistryObject<Item> GOD_ROBE=cloth("god_robe_token","god_robe","Guerreiro Deus de Asgard",6);
    public static final RegistryObject<Item> MARINER_SCALE=cloth("mariner_scale_token","mariner_scale","General Marina",6);
    public static final RegistryObject<Item> SURPLICE=cloth("surplice_token","surplice","Surplice",7);
    public static final RegistryObject<Item> GOD_CLOTH=cloth("god_cloth_token","god_cloth","God Cloth",8);
    public static final RegistryObject<Item> ATHENA_ARMOR=cloth("athena_armor_token","athena_armor","Armadura de Atena",8);

    static {
        for (ArmorLine line : ArmorLine.values()) modeled(line);
    }

    /** Conjuntos originais com modelo 3D próprio. */
    private static void modeled(ArmorLine line) {
        ClothArmorMaterial material = new ClothArmorMaterial(line.id, line.tier, () -> Ingredient.of(COSMO_SHARD.get()));
        ArmorItem.Type[] types = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};
        String[] names = {"helmet", "chestplate", "leggings", "boots"};
        RegistryObject<Item>[] pieces = new RegistryObject[4];
        for (int i = 0; i < 4; i++) {
            ArmorItem.Type type = types[i];
            pieces[i] = ITEMS.register(line.id + "_" + names[i], () -> new ModeledArmorItem(line, material, type, new Item.Properties()));
        }
        ARMOR_SETS.put(line.id, pieces);
    }

    private static RegistryObject<Item> cloth(String tokenId,String setId,String name,int tier) {
        ClothArmorMaterial material=new ClothArmorMaterial(setId,tier);
        RegistryObject<Item>[] pieces=new RegistryObject[]{
            armor(setId+"_helmet",material,ArmorItem.Type.HELMET), armor(setId+"_chestplate",material,ArmorItem.Type.CHESTPLATE),
            armor(setId+"_leggings",material,ArmorItem.Type.LEGGINGS), armor(setId+"_boots",material,ArmorItem.Type.BOOTS)};
        ARMOR_SETS.put(setId,pieces);
        return ITEMS.register(tokenId,()->new ClothTokenItem(new Item.Properties(),setId,name,tier));
    }
    private static RegistryObject<Item> armor(String id,ClothArmorMaterial material,ArmorItem.Type type) { return ITEMS.register(id,()->new ArmorItem(material,type,new Item.Properties())); }
    public static boolean grantArmorSet(ServerPlayer player,String setId) {
        RegistryObject<Item>[] pieces=ARMOR_SETS.get(setId); if(pieces==null)return false;
        for(RegistryObject<Item> piece:pieces) { ItemStack stack=new ItemStack(piece.get()); if(!player.getInventory().add(stack)) player.drop(stack,false); }
        return true;
    }
    private ModItems() {}
}
