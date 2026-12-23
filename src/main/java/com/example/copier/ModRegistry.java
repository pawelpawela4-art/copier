package com.example.copier;

import com.example.copier.block.CopierBlock;
import com.example.copier.block.CopierBlockEntity;
import com.example.copier.screen.CopierScreenHandler;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public final class ModRegistry {
    private ModRegistry() {
    }

    public static final Identifier COPIER_ID = Identifier.of(CopierMod.MOD_ID, "copier");

    public static final RegistryKey<Block> COPIER_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, COPIER_ID);
    public static final RegistryKey<Item> COPIER_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, COPIER_ID);

    public static final Block COPIER_BLOCK = Registry.register(
            Registries.BLOCK,
            COPIER_ID,
            new CopierBlock(AbstractBlock.Settings.create()
                    .registryKey(COPIER_BLOCK_KEY)
                    .strength(3.5f))
    );

    public static final Item COPIER_ITEM = Registry.register(
            Registries.ITEM,
            COPIER_ID,
            new BlockItem(COPIER_BLOCK, new Item.Settings().registryKey(COPIER_ITEM_KEY))
    );

    public static final BlockEntityType<CopierBlockEntity> COPIER_BLOCK_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            COPIER_ID,
            BlockEntityType.Builder.create(CopierBlockEntity::new, COPIER_BLOCK).build(null)
    );

    public static final ScreenHandlerType<CopierScreenHandler> COPIER_SCREEN_HANDLER = Registry.register(
            Registries.SCREEN_HANDLER,
            COPIER_ID,
            new ScreenHandlerType<CopierScreenHandler>(CopierScreenHandler::new, FeatureSet.empty())
    );

    /** Wywołanie tej metody wymusza inicjalizację statyczną i rejestrację wszystkich obiektów. */
    public static void register() {
        CopierMod.LOGGER.debug("Zarejestrowano bloki, przedmioty, BlockEntity i ScreenHandler kopiarki");
    }
}