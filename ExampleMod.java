
package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(ExampleMod.MODID)
public final class ExampleMod {

    public static final String MODID = "examplemod";

    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    // Register the explosive pickaxe
    public static final RegistryObject<Item> EXPLOSIVE_PICKAXE =
        ITEMS.register("explosive_pickaxe", () -> new Item(
            new Item.Properties()
                .setId(ITEMS.key("explosive_pickaxe"))
                .pickaxe(ToolMaterial.DIAMOND, 1.0F, -2.8F)
                .component(DataComponents.ITEM_NAME,
                    Component.literal("Explosive Pickaxe"))
                .component(DataComponents.ITEM_MODEL,
                    Identifier.withDefaultNamespace("diamond_pickaxe"))
        ) {

            @Override
            public boolean mineBlock(
                ItemStack stack,
                Level level,
                BlockState state,
                BlockPos pos,
                LivingEntity miner
            ) {

                if (level instanceof ServerLevel serverLevel) {

                    serverLevel.explode(
                        miner,
                        null,
                        null,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        3.0F,
                        false,
                        Level.ExplosionInteraction.TNT
                    );
                }

                return super.mineBlock(
                    stack, level, state, pos, miner
                );
            }
        });

    public ExampleMod(FMLJavaModLoadingContext context) {

        var modBusGroup = context.getModBusGroup();

        ITEMS.register(modBusGroup);

        BuildCreativeModeTabContentsEvent.BUS
            .addListener(ExampleMod::addCreative);
    }

    private static void addCreative(
        BuildCreativeModeTabContentsEvent event
    ) {

        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(EXPLOSIVE_PICKAXE);
        }
    }
}
