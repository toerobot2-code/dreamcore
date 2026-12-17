package com.dreamcore;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class DreamcoreMod implements ModInitializer {
    public static final String MOD_ID = "dreamcore";

    // The two dreams
    public static final RegistryKey<World> DREAM_PINK_HAZE =
            RegistryKey.of(RegistryKeys.WORLD, new Identifier(MOD_ID, "pink_haze"));
    public static final RegistryKey<World> DREAM_DROWNED_POOL =
            RegistryKey.of(RegistryKeys.WORLD, new Identifier(MOD_ID, "drowned_pool"));

    public static final Item PINK_PILLOW = Registry.register(Registries.ITEM,
            new Identifier(MOD_ID, "pink_dream_pillow"),
            new DreamPillowItem(new Item.Settings().maxCount(1), DREAM_PINK_HAZE,
                    "You fall asleep... and the haze welcomes you."));

    public static final Item BLUE_PILLOW = Registry.register(Registries.ITEM,
            new Identifier(MOD_ID, "blue_dream_pillow"),
            new DreamPillowItem(new Item.Settings().maxCount(1), DREAM_DROWNED_POOL,
                    "The water is warm. Nobody else is here."));

    public static final ItemGroup DREAM_GROUP = Registry.register(Registries.ITEM_GROUP,
            new Identifier(MOD_ID, "dreams"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(PINK_PILLOW))
                    .displayName(Text.translatable("itemGroup.dreamcore.dreams"))
                    .entries((ctx, entries) -> {
                        entries.add(PINK_PILLOW);
                        entries.add(BLUE_PILLOW);
                    }).build());

    private static final SoundEvent[] EERIE = {
            SoundEvents.AMBIENT_CAVE.value(),
            SoundEvents.BLOCK_BELL_RESONATE,
            SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(),
            SoundEvents.ENTITY_VILLAGER_AMBIENT,
            SoundEvents.BLOCK_WOODEN_DOOR_CLOSE,
            SoundEvents.ENTITY_GENERIC_SPLASH
    };

    @Override
    public void onInitialize() {
        // Occasional distant, wrong-sounding noises while inside a dream.
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            RegistryKey<World> key = world.getRegistryKey();
            if (!key.equals(DREAM_PINK_HAZE) && !key.equals(DREAM_DROWNED_POOL)) return;
            if (world.getTime() % 20 != 0) return;
            for (ServerPlayerEntity p : world.getPlayers()) {
                if (world.random.nextInt(45) == 0) {
                    SoundEvent s = EERIE[world.random.nextInt(EERIE.length)];
                    double dx = (world.random.nextDouble() - 0.5) * 24;
                    double dz = (world.random.nextDouble() - 0.5) * 24;
                    world.playSound(null, p.getX() + dx, p.getY(), p.getZ() + dz,
                            s, net.minecraft.sound.SoundCategory.AMBIENT,
                            0.6f, 0.4f + world.random.nextFloat() * 0.4f);
                }
            }
        });
    }
}
