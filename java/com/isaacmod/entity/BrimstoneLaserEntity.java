package com.isaacmod.entity;

import com.isaacmod.IsaacMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BrimstoneLaserEntity extends Entity {
    public static final int MODE_BRIMSTONE = 0;
    public static final int MODE_SYNERGY = 1;
    public static final int MODE_TECH = 2;

    private static final TrackedData<Float> END_X =
            DataTracker.registerData(BrimstoneLaserEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> END_Y =
            DataTracker.registerData(BrimstoneLaserEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> END_Z =
            DataTracker.registerData(BrimstoneLaserEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> MODE =
            DataTracker.registerData(BrimstoneLaserEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> THICKNESS =
            DataTracker.registerData(BrimstoneLaserEntity.class, TrackedDataHandlerRegistry.FLOAT);

    private int maxLife = 12;

    public BrimstoneLaserEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    public BrimstoneLaserEntity(World world, Vec3d start, Vec3d end, int mode, float thickness, int maxLife) {
        this(IsaacMod.LASER_ENTITY, world);
        this.setPosition(start.x, start.y, start.z);
        this.dataTracker.set(END_X, (float) end.x);
        this.dataTracker.set(END_Y, (float) end.y);
        this.dataTracker.set(END_Z, (float) end.z);
        this.dataTracker.set(MODE, mode);
        this.dataTracker.set(THICKNESS, thickness);
        this.maxLife = maxLife;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(END_X, 0.0f);
        builder.add(END_Y, 0.0f);
        builder.add(END_Z, 0.0f);
        builder.add(MODE, MODE_BRIMSTONE);
        builder.add(THICKNESS, 0.28f);
    }

    public Vec3d getEndPos() {
        return new Vec3d(this.dataTracker.get(END_X), this.dataTracker.get(END_Y), this.dataTracker.get(END_Z));
    }

    public int getMode() {
        return this.dataTracker.get(MODE);
    }

    public float getThickness() {
        return this.dataTracker.get(THICKNESS);
    }

    public int getMaxLife() {
        return maxLife;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getEntityWorld().isClient() && this.age >= this.maxLife) {
            this.discard();
        }
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 16384.0;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readCustomData(ReadView view) {
        this.dataTracker.set(END_X, view.getFloat("EndX", 0.0f));
        this.dataTracker.set(END_Y, view.getFloat("EndY", 0.0f));
        this.dataTracker.set(END_Z, view.getFloat("EndZ", 0.0f));
        this.dataTracker.set(MODE, view.getInt("Mode", MODE_BRIMSTONE));
        this.dataTracker.set(THICKNESS, view.getFloat("Thickness", 0.28f));
    }

    @Override
    protected void writeCustomData(WriteView view) {
        view.putFloat("EndX", this.dataTracker.get(END_X));
        view.putFloat("EndY", this.dataTracker.get(END_Y));
        view.putFloat("EndZ", this.dataTracker.get(END_Z));
        view.putInt("Mode", this.dataTracker.get(MODE));
        view.putFloat("Thickness", this.dataTracker.get(THICKNESS));
    }
}
