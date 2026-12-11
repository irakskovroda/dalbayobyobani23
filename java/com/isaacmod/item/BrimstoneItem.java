package com.isaacmod.item;

import com.isaacmod.entity.BrimstoneLaserEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;

public class BrimstoneItem extends Item {
    public BrimstoneItem(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.getItemCooldownManager().set(stack, 70);

        if (!world.isClient() && world instanceof ServerWorld serverWorld) {
            Vec3d start = user.getEyePos().subtract(0, 0.2, 0);
            Vec3d dir = user.getRotationVector().normalize();
            Vec3d end = start.add(dir.multiply(20.0));

            BrimstoneLaserEntity laser = new BrimstoneLaserEntity(serverWorld, start, end,
                    BrimstoneLaserEntity.MODE_BRIMSTONE, 0.30f, 12);
            serverWorld.spawnEntity(laser);

            Set<LivingEntity> hit = new HashSet<>();
            for (double d = 0.8; d <= 20.0; d += 0.5) {
                Vec3d p = start.add(dir.multiply(d));
                Box box = new Box(p.x - 0.7, p.y - 0.7, p.z - 0.7, p.x + 0.7, p.y + 0.7, p.z + 0.7);
                for (LivingEntity e : serverWorld.getEntitiesByClass(LivingEntity.class, box, ent -> ent != user)) {
                    if (hit.add(e)) {
                        e.damage(serverWorld, serverWorld.getDamageSources().indirectMagic(user, user), 10.0f);
                        e.setOnFireFor(2);
                    }
                }
            }
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 1.0f, 0.75f);
        }
        return ActionResult.SUCCESS;
    }
}
