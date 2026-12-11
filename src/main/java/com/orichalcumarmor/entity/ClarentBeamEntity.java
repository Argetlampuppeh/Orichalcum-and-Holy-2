package com.orichalcumarmor.entity;

import com.orichalcumarmor.registry.ModEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Penetrating crimson lightning beam ("Clarent, Blood Arthur!").
 * - Passes straight through terrain/blocks without destroying a single block
 * - 5x5 wide hit corridor (halfWidth = 2.5) across 30+ blocks (default 36)
 * - Deals 50 hearts (100 damage) to every enemy struck, crediting the wielder
 * - Triggers a massive non-destructive crimson-gold detonation at the beam endpoint
 */
public class ClarentBeamEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_DIR_X =
            SynchedEntityData.defineId(ClarentBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DIR_Y =
            SynchedEntityData.defineId(ClarentBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DIR_Z =
            SynchedEntityData.defineId(ClarentBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LENGTH =
            SynchedEntityData.defineId(ClarentBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HALF_WIDTH =
            SynchedEntityData.defineId(ClarentBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_AGE_TICKS =
            SynchedEntityData.defineId(ClarentBeamEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MAX_TICKS =
            SynchedEntityData.defineId(ClarentBeamEntity.class, EntityDataSerializers.INT);

    private static final DustParticleOptions CRIMSON_DUST =
            new DustParticleOptions(new Vector3f(0.92F, 0.05F, 0.14F), 2.15F);
    private static final DustParticleOptions SCARLET_FIRE_DUST =
            new DustParticleOptions(new Vector3f(1.0F, 0.24F, 0.06F), 1.85F);
    private static final DustParticleOptions WHITE_GOLD_SPARK =
            new DustParticleOptions(new Vector3f(1.0F, 0.94F, 0.72F), 1.45F);

    @Nullable
    private UUID ownerUuid;
    private float beamDamage = 100.0F;
    private boolean detonated = false;
    private final Set<UUID> hitEntities = new HashSet<>();

    public ClarentBeamEntity(EntityType<? extends ClarentBeamEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public static ClarentBeamEntity create(
            Level level,
            Player owner,
            Vec3 origin,
            Vec3 direction,
            float length,
            float halfWidth,
            float damage,
            int maxTicks
    ) {
        ClarentBeamEntity beam = new ClarentBeamEntity(ModEntities.CLARENT_BEAM.get(), level);
        Vec3 norm = direction.lengthSqr() > 1.0E-6 ? direction.normalize() : new Vec3(0, 0, 1);
        beam.setPos(origin.x, origin.y, origin.z);
        beam.ownerUuid = owner.getUUID();
        beam.beamDamage = damage;
        beam.entityData.set(DATA_DIR_X, (float) norm.x);
        beam.entityData.set(DATA_DIR_Y, (float) norm.y);
        beam.entityData.set(DATA_DIR_Z, (float) norm.z);
        beam.entityData.set(DATA_LENGTH, Math.max(30.0F, length));
        beam.entityData.set(DATA_HALF_WIDTH, Math.max(1.0F, halfWidth));
        beam.entityData.set(DATA_AGE_TICKS, 0);
        beam.entityData.set(DATA_MAX_TICKS, Math.max(12, maxTicks));
        return beam;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_DIR_X, 0.0F);
        builder.define(DATA_DIR_Y, 0.0F);
        builder.define(DATA_DIR_Z, 1.0F);
        builder.define(DATA_LENGTH, 36.0F);
        builder.define(DATA_HALF_WIDTH, 2.5F);
        builder.define(DATA_AGE_TICKS, 0);
        builder.define(DATA_MAX_TICKS, 26);
    }

    public Vec3 getBeamDirection() {
        Vec3 dir = new Vec3(
                this.entityData.get(DATA_DIR_X),
                this.entityData.get(DATA_DIR_Y),
                this.entityData.get(DATA_DIR_Z)
        );
        return dir.lengthSqr() > 1.0E-6 ? dir.normalize() : new Vec3(0, 0, 1);
    }

    public float getBeamLength() {
        return this.entityData.get(DATA_LENGTH);
    }

    public float getBeamHalfWidth() {
        return this.entityData.get(DATA_HALF_WIDTH);
    }

    public int getBeamAgeTicks() {
        return this.entityData.get(DATA_AGE_TICKS);
    }

    public int getBeamMaxTicks() {
        return this.entityData.get(DATA_MAX_TICKS);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 16384.0;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        int age = getBeamAgeTicks();
        int maxTicks = getBeamMaxTicks();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            Vec3 origin = this.position();
            Vec3 dir = getBeamDirection();
            float totalLength = getBeamLength();
            float halfWidth = getBeamHalfWidth();

            // Beam surges across the full 36+ blocks over the first 4 ticks (0.2s)
            float progress = Mth.clamp((age + 1) / 4.0F, 0.25F, 1.0F);
            float activeLength = totalLength * progress;
            Vec3 currentEnd = origin.add(dir.scale(activeLength));

            Player owner = ownerUuid != null ? serverLevel.getPlayerByUUID(ownerUuid) : null;

            // Damage everything inside the 5x5 penetrating beam corridor
            if (age <= 8) {
                damageCorridor(serverLevel, owner, origin, dir, activeLength, halfWidth);
            }

            // Spawn dense crimson plasma & crackling lightning particles along the beam
            if (age <= maxTicks - 5) {
                spawnBeamParticles(serverLevel, origin, dir, activeLength, halfWidth, age);
            }

            // Visual detonation at the end of the path (zero block destruction!)
            if (!detonated && age >= 4) {
                detonated = true;
                Vec3 endPoint = origin.add(dir.scale(totalLength));
                triggerVisualDetonation(serverLevel, owner, endPoint, halfWidth);
            }

            age++;
            this.entityData.set(DATA_AGE_TICKS, age);
            if (age >= maxTicks) {
                this.discard();
            }
        }
    }

    private void damageCorridor(
            ServerLevel level,
            @Nullable Player owner,
            Vec3 origin,
            Vec3 dir,
            float activeLength,
            float halfWidth
    ) {
        Vec3 end = origin.add(dir.scale(activeLength));
        AABB searchBounds = new AABB(origin, end).inflate(halfWidth + 1.5);
        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBounds,
                e -> e.isAlive() && !e.isSpectator()
                        && (ownerUuid == null || !e.getUUID().equals(ownerUuid))
                        && !hitEntities.contains(e.getUUID())
        );

        DamageSource source = owner != null
                ? level.damageSources().indirectMagic(this, owner)
                : level.damageSources().magic();

        for (LivingEntity target : candidates) {
            Vec3 center = target.getBoundingBox().getCenter();
            Vec3 rel = center.subtract(origin);
            double along = rel.dot(dir);
            if (along < -0.75 || along > activeLength + 1.25) {
                continue;
            }
            Vec3 closestPoint = origin.add(dir.scale(Mth.clamp(along, 0.0, activeLength)));
            double radialDist = center.distanceTo(closestPoint);
            double targetPadding = Math.max(target.getBbWidth(), target.getBbHeight()) * 0.45;
            if (radialDist <= halfWidth + targetPadding) {
                strikeEntity(level, target, source, dir);
            }
        }
    }

    private void triggerVisualDetonation(
            ServerLevel level,
            @Nullable Player owner,
            Vec3 endPoint,
            float halfWidth
    ) {
        double blastRadius = Math.max(4.75, halfWidth + 2.25);
        AABB blastBox = new AABB(endPoint, endPoint).inflate(blastRadius + 1.0);
        List<LivingEntity> victims = level.getEntitiesOfClass(
                LivingEntity.class,
                blastBox,
                e -> e.isAlive() && !e.isSpectator()
                        && (ownerUuid == null || !e.getUUID().equals(ownerUuid))
                        && !hitEntities.contains(e.getUUID())
        );

        DamageSource source = owner != null
                ? level.damageSources().indirectMagic(this, owner)
                : level.damageSources().magic();

        for (LivingEntity target : victims) {
            if (target.getBoundingBox().getCenter().distanceTo(endPoint) <= blastRadius + 0.6) {
                Vec3 pushDir = target.position().subtract(endPoint);
                strikeEntity(level, target, source, pushDir.lengthSqr() > 1.0E-4 ? pushDir.normalize() : getBeamDirection());
            }
        }

        // Thunderous, unmistakable impact audio (zero blocks harmed)
        level.playSound(null, endPoint.x, endPoint.y, endPoint.z,
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2.2F, 0.72F);
        level.playSound(null, endPoint.x, endPoint.y, endPoint.z,
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.8F, 1.15F);
        level.playSound(null, endPoint.x, endPoint.y, endPoint.z,
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.4F, 1.25F);

        // Massive visual crimson-gold detonation burst (strictly particles, zero block destruction)
        level.sendParticles(ParticleTypes.FLASH, endPoint.x, endPoint.y, endPoint.z, 2, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, endPoint.x, endPoint.y, endPoint.z, 4, 1.6, 1.6, 1.6, 0.0);
        level.sendParticles(CRIMSON_DUST, endPoint.x, endPoint.y, endPoint.z, 95, 2.8, 2.8, 2.8, 0.12);
        level.sendParticles(SCARLET_FIRE_DUST, endPoint.x, endPoint.y, endPoint.z, 65, 2.3, 2.3, 2.3, 0.14);
        level.sendParticles(WHITE_GOLD_SPARK, endPoint.x, endPoint.y, endPoint.z, 48, 1.8, 1.8, 1.8, 0.18);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, endPoint.x, endPoint.y, endPoint.z, 60, 2.6, 2.6, 2.6, 0.45);
        level.sendParticles(ParticleTypes.FLAME, endPoint.x, endPoint.y, endPoint.z, 55, 2.0, 2.0, 2.0, 0.28);
        level.sendParticles(ParticleTypes.LAVA, endPoint.x, endPoint.y, endPoint.z, 28, 1.8, 1.8, 1.8, 0.2);

        // Radial shockwave ring of fiery embers & electric arcs
        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0 * i) / 24.0;
            double rx = Math.cos(angle) * 3.4;
            double rz = Math.sin(angle) * 3.4;
            level.sendParticles(CRIMSON_DUST, endPoint.x + rx, endPoint.y, endPoint.z + rz, 2, 0.25, 0.5, 0.25, 0.02);
            level.sendParticles(ParticleTypes.END_ROD, endPoint.x + rx * 0.7, endPoint.y + 0.3, endPoint.z + rz * 0.7, 1, 0.1, 0.4, 0.1, 0.12);
        }
    }

    private void strikeEntity(ServerLevel level, LivingEntity target, DamageSource source, Vec3 pushDir) {
        hitEntities.add(target.getUUID());
        target.invulnerableTime = 0;
        target.igniteForSeconds(8.0F);
        target.hurt(source, beamDamage);
        target.push(pushDir.x * 0.85, 0.35, pushDir.z * 0.85);
        target.hurtMarked = true;

        Vec3 hitPos = target.getBoundingBox().getCenter();
        level.sendParticles(CRIMSON_DUST, hitPos.x, hitPos.y, hitPos.z, 18, 0.6, 0.8, 0.6, 0.08);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hitPos.x, hitPos.y, hitPos.z, 14, 0.5, 0.7, 0.5, 0.22);
    }

    private void spawnBeamParticles(
            ServerLevel level,
            Vec3 origin,
            Vec3 dir,
            float activeLength,
            float halfWidth,
            int age
    ) {
        // Construct orthonormal frame perpendicular to beam direction
        Vec3 refUp = Math.abs(dir.y) > 0.92 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 right = dir.cross(refUp).normalize();
        Vec3 up = right.cross(dir).normalize();

        double step = age < 6 ? 1.1 : 2.1;
        for (double dist = 1.0; dist <= activeLength; dist += step) {
            Vec3 base = origin.add(dir.scale(dist));

            // Core crimson plasma & blazing gold sparks
            level.sendParticles(CRIMSON_DUST, base.x, base.y, base.z, 2, 0.75, 0.75, 0.75, 0.02);

            // Spiraling crimson electricity around the 5x5 outer envelope
            double spiralAngle = dist * 0.55 + age * 1.15;
            double radius = halfWidth * (0.68 + 0.32 * Math.sin(dist * 0.9 + age));
            Vec3 arcPos = base
                    .add(right.scale(Math.cos(spiralAngle) * radius))
                    .add(up.scale(Math.sin(spiralAngle) * radius));
            level.sendParticles(SCARLET_FIRE_DUST, arcPos.x, arcPos.y, arcPos.z, 1, 0.25, 0.25, 0.25, 0.02);

            if (((int) dist + age) % 2 == 0) {
                Vec3 oppPos = base
                        .add(right.scale(-Math.cos(spiralAngle) * radius * 0.85))
                        .add(up.scale(-Math.sin(spiralAngle) * radius * 0.85));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, oppPos.x, oppPos.y, oppPos.z, 2, 0.35, 0.35, 0.35, 0.14);
                level.sendParticles(WHITE_GOLD_SPARK, base.x, base.y, base.z, 1, 0.4, 0.4, 0.4, 0.04);
            }

            if (age < 10 && ((int) dist) % 3 == 0) {
                level.sendParticles(ParticleTypes.FLAME, base.x, base.y, base.z, 2, 0.85, 0.85, 0.85, 0.06);
                level.sendParticles(ParticleTypes.END_ROD, arcPos.x, arcPos.y, arcPos.z, 1, 0.15, 0.15, 0.15, 0.04);
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) ownerUuid = tag.getUUID("Owner");
        beamDamage = tag.contains("BeamDamage") ? tag.getFloat("BeamDamage") : 100.0F;
        detonated = tag.getBoolean("Detonated");
        this.entityData.set(DATA_DIR_X, tag.getFloat("DirX"));
        this.entityData.set(DATA_DIR_Y, tag.getFloat("DirY"));
        this.entityData.set(DATA_DIR_Z, tag.getFloat("DirZ"));
        this.entityData.set(DATA_LENGTH, Math.max(30.0F, tag.getFloat("Length")));
        this.entityData.set(DATA_HALF_WIDTH, Math.max(1.0F, tag.getFloat("HalfWidth")));
        this.entityData.set(DATA_AGE_TICKS, tag.getInt("AgeTicks"));
        this.entityData.set(DATA_MAX_TICKS, Math.max(12, tag.getInt("MaxTicks")));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerUuid != null) tag.putUUID("Owner", ownerUuid);
        tag.putFloat("BeamDamage", beamDamage);
        tag.putBoolean("Detonated", detonated);
        tag.putFloat("DirX", this.entityData.get(DATA_DIR_X));
        tag.putFloat("DirY", this.entityData.get(DATA_DIR_Y));
        tag.putFloat("DirZ", this.entityData.get(DATA_DIR_Z));
        tag.putFloat("Length", this.entityData.get(DATA_LENGTH));
        tag.putFloat("HalfWidth", this.entityData.get(DATA_HALF_WIDTH));
        tag.putInt("AgeTicks", this.entityData.get(DATA_AGE_TICKS));
        tag.putInt("MaxTicks", this.entityData.get(DATA_MAX_TICKS));
    }
}
