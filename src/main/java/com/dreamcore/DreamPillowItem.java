package com.dreamcore;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public class DreamPillowItem extends Item {
    private final RegistryKey<World> target;
    private final String enterMessage;

    public DreamPillowItem(Settings settings, RegistryKey<World> target, String enterMessage) {
        super(settings);
        this.target = target;
        this.enterMessage = enterMessage;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient || !(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.success(stack);
        }
        MinecraftServer server = player.getServer();
        if (server == null) return TypedActionResult.pass(stack);

        if (world.getRegistryKey().equals(target)) {
            wakeUp(server, player);
        } else {
            ServerWorld dream = server.getWorld(target);
            if (dream == null) return TypedActionResult.fail(stack);
            int x = player.getBlockX();
            int z = player.getBlockZ();
            double y = dream.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
            fade(player);
            player.teleport(dream, x + 0.5, y, z + 0.5, player.getYaw(), player.getPitch());
            player.sendMessage(Text.literal(enterMessage).formatted(Formatting.ITALIC, Formatting.LIGHT_PURPLE), true);
        }
        player.getItemCooldownManager().set(this, 100);
        return TypedActionResult.success(stack);
    }

    private void wakeUp(MinecraftServer server, ServerPlayerEntity player) {
        ServerWorld overworld = server.getOverworld();
        BlockPos spawn = player.getSpawnPointPosition();
        double x, y, z;
        if (spawn != null && player.getSpawnPointDimension() == World.OVERWORLD) {
            x = spawn.getX() + 0.5; y = spawn.getY() + 1; z = spawn.getZ() + 0.5;
        } else {
            BlockPos ws = overworld.getSpawnPos();
            x = ws.getX() + 0.5; z = ws.getZ() + 0.5;
            y = overworld.getTopY(Heightmap.Type.MOTION_BLOCKING, ws.getX(), ws.getZ());
        }
        fade(player);
        player.teleport(overworld, x, y, z, player.getYaw(), player.getPitch());
        player.sendMessage(Text.literal("You wake up. It felt familiar...").formatted(Formatting.ITALIC, Formatting.GRAY), true);
    }

    private void fade(ServerPlayerEntity player) {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 30, 0, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0, false, false));
        player.getServerWorld().playSound(null, player.getBlockPos(),
                SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.PLAYERS, 0.8f, 0.5f);
    }
}
