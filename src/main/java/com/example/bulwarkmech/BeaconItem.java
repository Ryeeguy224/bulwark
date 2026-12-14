package com.example.bulwarkmech;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class BeaconItem extends Item {
    public BeaconItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) return InteractionResultHolder.success(stack);

        HitResult hit = player.pick(48.0D, 1.0F, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK) {
            return fail(player, stack, "Aim at the ground within 48 blocks.");
        }
        BlockPos target = block.getBlockPos().relative(block.getDirection());
        if (!server.canSeeSky(target)) return fail(player, stack, "The drop needs open sky.");

        List<? extends BulwarkEntity> owned = server.getEntities(BulwarkMod.BULWARK.get(),
                e -> e.isAlive() && e.isOwner(player));
        BulwarkEntity mech;
        if (owned.isEmpty()) {
            mech = BulwarkMod.BULWARK.get().create(server);
            if (mech == null) return InteractionResultHolder.fail(stack);
            mech.setOwner(player);
            mech.moveTo(target.getX() + 0.5, target.getY() + 40, target.getZ() + 0.5, player.getYRot() + 180, 0);
            mech.startDrop();
            server.addFreshEntity(mech);
        } else {
            mech = owned.get(0);
            if (mech.isVehicle()) return fail(player, stack, "Your Bulwark is occupied.");
            mech.teleportTo(target.getX() + 0.5, target.getY() + 40, target.getZ() + 0.5);
            mech.startDrop();
        }
        player.getCooldowns().addCooldown(this, 20 * 30);
        player.displayClientMessage(Component.literal("Bulwark inbound. Stand clear."), true);
        return InteractionResultHolder.success(stack);
    }

    private static InteractionResultHolder<ItemStack> fail(Player player, ItemStack stack, String message) {
        player.displayClientMessage(Component.literal(message), true);
        return InteractionResultHolder.fail(stack);
    }
}
