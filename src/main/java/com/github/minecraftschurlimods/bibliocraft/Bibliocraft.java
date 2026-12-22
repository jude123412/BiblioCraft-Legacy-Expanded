package com.github.minecraftschurlimods.bibliocraft;

import com.github.minecraftschurlimods.bibliocraft.api.BibliocraftApi;
import com.github.minecraftschurlimods.bibliocraft.apiimpl.BibliocraftWoodTypeRegistryImpl;
import com.github.minecraftschurlimods.bibliocraft.init.BCRegistries;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(value = BibliocraftApi.MOD_ID)
public final class Bibliocraft
{
    public Bibliocraft()
    {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, BCConfig.CLIENT_SPEC);
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        BCEventHandler.init(bus);
        ((BibliocraftWoodTypeRegistryImpl) BibliocraftApi.getWoodTypeRegistry()).register();
        BCRegistries.init(bus);
    }
}
