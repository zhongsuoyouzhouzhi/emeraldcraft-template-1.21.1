package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ModDamageTypeTagsProvider extends DamageTypeTagsProvider {

    public ModDamageTypeTagsProvider(PackOutput output,
                                     CompletableFuture<HolderLookup.Provider> lookupProvider,
                                     ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, EmeraldCraft.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(DamageTypeTags.BYPASSES_ARMOR)
                .add(ModDamageTypes.EMERALD_RADIATION)
                .add(ModDamageTypes.INFERNO_BURST);
        this.tag(DamageTypeTags.BYPASSES_COOLDOWN)
                .add(ModDamageTypes.EMERALD_RADIATION)
                .add(ModDamageTypes.INFERNO_BURST);
        this.tag(DamageTypeTags.BYPASSES_EFFECTS)
                .add(ModDamageTypes.INFERNO_BURST);
        this.tag(DamageTypeTags.BYPASSES_RESISTANCE)
                .add(ModDamageTypes.INFERNO_BURST);
        this.tag(DamageTypeTags.BYPASSES_ENCHANTMENTS)
                .add(ModDamageTypes.INFERNO_BURST);
        this.tag(DamageTypeTags.BYPASSES_INVULNERABILITY)
                .add(ModDamageTypes.INFERNO_BURST);
    }
}