package com.isaacmod.client.renderer;

import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.util.math.Vec3d;

public class BrimstoneLaserRenderState extends EntityRenderState {
    public Vec3d deltaEnd = Vec3d.ZERO;
    public int mode = 0;
    public float thickness = 0.28f;
    public float lifeProgress = 0.0f;
}
