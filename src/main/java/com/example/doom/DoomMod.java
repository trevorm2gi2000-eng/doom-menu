package com.example.doom;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class DoomMod implements ModInitializer {
    private final Map<UUID, Long> lastUse = new HashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(ActionPayload.TYPE, ActionPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            int id = payload.action();
            if (!allowed(player) || id < 0 || id >= Action.values().length) return;
            int power = Math.max(1, Math.min(5, payload.power()));
            if (payload.wand()) {
                ItemStack wand = new ItemStack(Items.BLAZE_ROD);
                wand.set(DataComponents.CUSTOM_NAME, Component.literal(wandName(Action.values()[id], power)));
                wand.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
                player.getInventory().add(wand);
            } else {
                strike(player, Action.values()[id], power);
            }
        });

        UseItemCallback.EVENT.register((user, world, hand) -> {
            ItemStack stack = user.getItemInHand(hand);
            Component name = stack.get(DataComponents.CUSTOM_NAME);
            if (!stack.is(Items.BLAZE_ROD) || name == null) return InteractionResult.PASS;
            for (Action a : Action.values()) {
                for (int power = 1; power <= 5; power++) {
                    if (!name.getString().equals(wandName(a, power))) continue;
                    if (user instanceof ServerPlayer player && allowed(player)) strike(player, a, power);
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });
    }

    private static String wandName(Action a, int power) {
        return "Doom Wand: " + a.label + " x" + power;
    }

    // Checked on the server, so non-operators can't use the menu or a renamed rod
    private boolean allowed(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (server.getPlayerList().isOp(player.nameAndId())) return true;
        player.displayClientMessage(Component.literal("You need operator permission (or cheats on)."), true);
        return false;
    }

    private void strike(ServerPlayer player, Action action, int power) {
        long now = player.level().getGameTime();
        Long last = lastUse.get(player.getUUID());
        if (last != null && now >= last && now - last < 20) return;
        lastUse.put(player.getUUID(), now);

        MinecraftServer server = player.level().getServer();
        Vec3 target = player.pick(100, 0, false).getLocation();
        int waves = action == Action.CLEAR ? 1 : power;
        for (int w = 0; w < waves; w++) {
            Vec3 spot = w == 0 ? target : target.add(Math.cos(w * 1.7) * 6, w * 2, Math.sin(w * 1.7) * 6);
            var source = server.createCommandSourceStack()
                    .withLevel(player.level()).withPosition(spot).withSuppressedOutput();
            server.getCommands().performPrefixedCommand(source,
                    "function doom:" + action.name().toLowerCase(Locale.ROOT));
        }
    }
}
