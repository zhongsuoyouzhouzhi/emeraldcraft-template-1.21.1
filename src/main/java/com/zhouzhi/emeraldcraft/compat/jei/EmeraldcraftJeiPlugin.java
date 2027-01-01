package com.zhouzhi.emeraldcraft.compat.jei;

import com.zhouzhi.emeraldcraft.init.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;

import java.util.Arrays;
import java.util.List;

@JeiPlugin
public class EmeraldcraftJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.parse("emeraldcraft:jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        // region 在注册前检查 JEI 是否加载
        if (!ModList.get().isLoaded("jei")) return;
        // endregion
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new BlockInteractionCategoryJei(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // region 在注册前检查 JEI 是否加载
        if (!ModList.get().isLoaded("jei")) return;
        // endregion
        var input = ModItems.REFINED_EMERALD.get().getDefaultInstance();
        var target = ModItems.REFINED_EMERALD_BLOCK.get().getDefaultInstance();
        var output = ModItems.REFINED_EMERALD_BLOCK_2.get().getDefaultInstance();
        var recipe = new BlockInteractionJeiRecipe(input, target, output);
        registration.addRecipes(JeiRecipeTypes.BLOCK_INTERACTION, List.of(recipe));

        input = ModItems.REFINED_EMERALD_T_2.get().getDefaultInstance();
        target = ModItems.REFINED_EMERALD_BLOCK_2.get().getDefaultInstance();
        output = ModItems.REFINED_EMERALD_BLOCK_3.get().getDefaultInstance();
        recipe = new BlockInteractionJeiRecipe(input, target, output);
        registration.addRecipes(JeiRecipeTypes.BLOCK_INTERACTION, List.of(recipe));

        addInfo(registration, "refined_emerald_spear", "active", "passive");
        addInfo(registration, "refined_emerald_spear_t_2", "active", "passive");
        addInfo(registration, "refined_emerald_spear_t_3", "active", "passive");
        addInfo(registration, "void_emerald_spear", "active", "passive");
        addInfo(registration, "lava_emerald_spear", "active", "passive");
        addInfo(registration, "lava_emerald_spear_t_2", "active", "passive");
        addInfo(registration, "genesis_emerald_spear", "active", "passive");
        addInfo(registration, "inferno_emerald_spear", "active", "passive");
        addInfo(registration, "oblivion_emerald_spear", "active", "passive");
        addInfo(registration, "singularity_emerald_spear", "active", "passive");
        addInfo(registration, "conflict_emerald_spear", "active", "passive");
        addInfo(registration, "chaos_emerald_spear", "active", "passive");
        addInfo(registration, "mutation_emerald_spear", "active", "passive");
        addInfo(registration, "singularity_emerald_sword", "desc1", "desc2", "desc3");
        addInfo(registration, "singularity_emerald_axe", "desc1", "desc2", "desc3");
        addInfo(registration, "singularity_emerald_pickaxe", "desc1", "desc2", "desc3");
        addInfo(registration, "singularity_emerald_shovel", "desc1", "desc2", "desc3");
        addInfo(registration, "singularity_emerald_hoe", "desc1", "desc2");
        addInfo(registration, "singularity_emerald_helmet", "desc1", "desc2", "desc3");
        addInfo(registration, "singularity_emerald_chestplate", "desc1", "desc2");
        addInfo(registration, "singularity_emerald_leggings", "desc1", "desc2");
        addInfo(registration, "singularity_emerald_boots", "desc1", "desc2");
        addInfo(registration, "singularity_shield", "skill");
        addInfo(registration, "singularity_emerald", "desc");
        addInfo(registration, "singularity_altar", "desc");
    }

    private static void addInfo(IRecipeRegistration registration, String id, String... suffixes) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("emeraldcraft", id));
        if (item == null || item == Items.AIR) {
            return;
        }
        Component[] lines = Arrays.stream(suffixes)
                .map(suffix -> (Component) Component.translatable("tooltip.emeraldcraft." + id + "." + suffix))
                .toArray(Component[]::new);
        registration.addIngredientInfo(item, lines);
    }
}
