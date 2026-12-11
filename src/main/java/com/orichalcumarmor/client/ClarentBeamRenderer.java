package com.orichalcumarmor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.orichalcumarmor.entity.ClarentBeamEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Renders Clarent's "Clarent, Blood Arthur!" crimson lightning torrent:
 * - Translucent additive multi-shell beam (blazing white-gold core + scarlet plasma + wide 5x5 crimson aura)
 *   tuned so the beam looks massive and explosive without obstructing player vision.
 * - 8 violent jagged crimson & white-gold lightning arcs snapping down the 36+ block shaft.
 * - Surging shockwave rings + non-destructive crimson-gold detonation flare at the endpoint.
 */
public class ClarentBeamRenderer extends EntityRenderer<ClarentBeamEntity> {
    private static final ResourceLocation WHITE_TEX =
            ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public ClarentBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(ClarentBeamEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        // Never frustum-cull a 36+ block beam just because its origin block left screen edge
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(ClarentBeamEntity entity) {
        return WHITE_TEX;
    }

    @Override
    public void render(
            ClarentBeamEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        float age = entity.getBeamAgeTicks() + partialTick;
        float maxTicks = Math.max(12.0F, entity.getBeamMaxTicks());
        if (age >= maxTicks) return;

        Vec3 dir = entity.getBeamDirection();
        float totalLength = entity.getBeamLength();
        float halfWidth = entity.getBeamHalfWidth();

        // Beam rockets to full length over the first 4 ticks, then surges and dissipates cleanly
        float reachFraction = Mth.clamp(age / 4.0F, 0.15F, 1.0F);
        float beamLen = totalLength * reachFraction;

        float fade;
        if (age < 3.0F) {
            fade = Mth.clamp(age / 2.2F, 0.25F, 1.0F);
        } else {
            float decayT = Mth.clamp((age - 4.0F) / Math.max(1.0F, maxTicks - 4.0F), 0.0F, 1.0F);
            fade = (1.0F - decayT * decayT);
        }
        float pulse = 0.92F + 0.12F * Mth.sin(age * 2.4F);

        // Orthonormal basis aligned with the beam vector
        Vec3 refUp = Math.abs(dir.y) > 0.92 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 right = dir.cross(refUp).normalize();
        Vec3 up = right.cross(dir).normalize();

        poseStack.pushPose();
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lightning());

        // 1. Blazing white-gold inner core (bright, crisp center like Mordred's Noble Phantasm)
        drawBeamTube(consumer, mat, dir, right, up, 0.0F, beamLen,
                halfWidth * 0.22F * pulse * (0.45F + 0.55F * fade),
                8, 255, 244, 198, (int) (210 * fade));

        // 2. Fiery scarlet-crimson plasma middle sheath
        drawBeamTube(consumer, mat, dir, right, up, 0.0F, beamLen,
                halfWidth * 0.54F * pulse * (0.55F + 0.45F * fade),
                10, 245, 28, 42, (int) (132 * fade));

        // 3. Outer 5x5 translucent crimson blast envelope (kept soft alpha so terrain/mobs stay readable)
        drawBeamTube(consumer, mat, dir, right, up, 0.0F, beamLen,
                halfWidth * 0.92F * pulse,
                12, 185, 8, 28, (int) (54 * fade));

        // 4. Eight jagged crimson & white-gold lightning arcs cracking around the full 5x5 beam
        int tickSeed = entity.getId() * 31 + entity.getBeamAgeTicks() * 17;
        for (int b = 0; b < 8; b++) {
            boolean whiteHot = (b % 2 == 0);
            int r = whiteHot ? 255 : 240;
            int g = whiteHot ? 236 : 22;
            int bl = whiteHot ? 170 : 40;
            int a = (int) ((whiteHot ? 215 : 185) * fade);
            float ribbonHalf = whiteHot ? 0.11F : 0.17F;
            drawJaggedLightningArc(consumer, mat, dir, right, up, beamLen, halfWidth, b, tickSeed, ribbonHalf, r, g, bl, a);
        }

        // 5. Surging shockwave rings rushing from sword tip down the beam
        for (int ring = 0; ring < 5; ring++) {
            float cycle = ((age * 0.24F + ring * 0.2F) % 1.0F);
            float ringDist = cycle * beamLen;
            float ringRadius = halfWidth * (0.65F + 0.48F * Mth.sin(cycle * Mth.PI));
            int ringAlpha = (int) (135 * fade * (1.0F - Math.abs(cycle - 0.5F) * 1.4F));
            if (ringAlpha > 8) {
                drawShockwaveRing(consumer, mat, dir, right, up, ringDist, ringRadius, 0.42F, 14, 255, 64, 52, ringAlpha);
            }
        }

        // 6. Visual detonation at the end of the 36+ block path (no block destruction)
        if (age >= 3.5F) {
            float detAge = age - 3.5F;
            float detNorm = Mth.clamp(detAge / Math.max(1.0F, maxTicks - 3.5F), 0.0F, 1.0F);
            float detFade = (1.0F - detNorm) * (1.0F - detNorm * 0.5F);
            float detRadius = halfWidth * (1.15F + 1.55F * Mth.sqrt(detNorm));
            Vec3 endCenter = dir.scale(totalLength);

            // Inner white-gold blinding flash core
            drawDetonationBurst(consumer, mat, endCenter, detRadius * 0.42F, 255, 245, 200, (int) (210 * detFade));
            // Outer expanding crimson shockwave dome
            drawDetonationBurst(consumer, mat, endCenter, detRadius, 220, 16, 36, (int) (115 * detFade));

            // Orthogonal shockwave rings radiating out from the impact sphere
            drawShockwaveRing(consumer, mat, new Vec3(0, 1, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1),
                    0.0F, detRadius * 1.32F, 0.65F, 18, 255, 80, 48, (int) (165 * detFade), endCenter);
            drawShockwaveRing(consumer, mat, dir, right, up,
                    totalLength, detRadius * 1.2F, 0.55F, 18, 255, 220, 145, (int) (150 * detFade));

            // Four explosive lightning pillars shooting outward from detonation center
            for (int p = 0; p < 4; p++) {
                double ang = (p * Math.PI * 0.5) + detAge * 0.12;
                Vec3 pillarDir = new Vec3(Math.cos(ang) * 0.55, 0.84, Math.sin(ang) * 0.55).normalize();
                Vec3 pRight = pillarDir.cross(new Vec3(1, 0, 0));
                if (pRight.lengthSqr() < 1.0E-4) pRight = pillarDir.cross(new Vec3(0, 0, 1));
                pRight = pRight.normalize();
                Vec3 pUp = pRight.cross(pillarDir).normalize();
                drawJaggedLightningArc(consumer, mat, pillarDir, pRight, pUp,
                        detRadius * 1.85F, 1.4F, p + 10, tickSeed + p * 13, 0.16F,
                        255, 232, 165, (int) (200 * detFade), endCenter);
            }
        }

        poseStack.popPose();
    }

    private static void drawBeamTube(
            VertexConsumer consumer,
            Matrix4f mat,
            Vec3 dir,
            Vec3 right,
            Vec3 up,
            float startDist,
            float endDist,
            float radius,
            int sides,
            int r,
            int g,
            int b,
            int a
    ) {
        if (a <= 2 || radius <= 0.01F || endDist <= startDist) return;
        Vec3 startPos = dir.scale(startDist);
        Vec3 endPos = dir.scale(endDist);
        float tipRadius = radius * 1.18F;

        for (int i = 0; i < sides; i++) {
            float ang0 = (float) (2.0 * Math.PI * i / sides);
            float ang1 = (float) (2.0 * Math.PI * (i + 1) / sides);

            Vec3 off0 = right.scale(Mth.cos(ang0)).add(up.scale(Mth.sin(ang0)));
            Vec3 off1 = right.scale(Mth.cos(ang1)).add(up.scale(Mth.sin(ang1)));

            Vec3 p0 = startPos.add(off0.scale(radius));
            Vec3 p1 = startPos.add(off1.scale(radius));
            Vec3 p2 = endPos.add(off1.scale(tipRadius));
            Vec3 p3 = endPos.add(off0.scale(tipRadius));

            emitDoubleSidedQuad(consumer, mat, p0, p1, p2, p3, r, g, b, a);
        }
    }

    private static void drawJaggedLightningArc(
            VertexConsumer consumer,
            Matrix4f mat,
            Vec3 dir,
            Vec3 right,
            Vec3 up,
            float length,
            float halfWidth,
            int boltIndex,
            int seed,
            float ribbonHalf,
            int r,
            int g,
            int b,
            int a
    ) {
        drawJaggedLightningArc(consumer, mat, dir, right, up, length, halfWidth, boltIndex, seed, ribbonHalf, r, g, b, a, Vec3.ZERO);
    }

    private static void drawJaggedLightningArc(
            VertexConsumer consumer,
            Matrix4f mat,
            Vec3 dir,
            Vec3 right,
            Vec3 up,
            float length,
            float halfWidth,
            int boltIndex,
            int seed,
            float ribbonHalf,
            int r,
            int g,
            int b,
            int a,
            Vec3 originOffset
    ) {
        if (a <= 2 || length <= 0.5F) return;
        int segments = Math.max(8, (int) (length / 1.9F));
        double baseAngle = (Math.PI * 2.0 * boltIndex) / 8.0 + hash01(seed + boltIndex * 19) * 0.7;

        Vec3 prev = originOffset;
        for (int s = 1; s <= segments; s++) {
            float t = (float) s / segments;
            double dist = t * length;
            double twist = baseAngle + t * 5.2 + (hash01(seed + s * 37 + boltIndex * 101) - 0.5) * 1.15;
            double rad = halfWidth * (0.45 + 0.65 * hash01(seed + s * 53 + boltIndex * 71));
            if (s == segments) rad *= 0.6;

            Vec3 curr = originOffset
                    .add(dir.scale(dist))
                    .add(right.scale(Math.cos(twist) * rad))
                    .add(up.scale(Math.sin(twist) * rad));

            // Crossed double-ribbon so the lightning bolt reads crisp from any angle
            Vec3 wA = right.scale(ribbonHalf);
            Vec3 wB = up.scale(ribbonHalf);
            emitDoubleSidedQuad(consumer, mat, prev.subtract(wA), prev.add(wA), curr.add(wA), curr.subtract(wA), r, g, b, a);
            emitDoubleSidedQuad(consumer, mat, prev.subtract(wB), prev.add(wB), curr.add(wB), curr.subtract(wB), r, g, b, a);
            prev = curr;
        }
    }

    private static void drawShockwaveRing(
            VertexConsumer consumer,
            Matrix4f mat,
            Vec3 dir,
            Vec3 right,
            Vec3 up,
            float dist,
            float radius,
            float bandWidth,
            int sides,
            int r,
            int g,
            int b,
            int a
    ) {
        drawShockwaveRing(consumer, mat, dir, right, up, dist, radius, bandWidth, sides, r, g, b, a, Vec3.ZERO);
    }

    private static void drawShockwaveRing(
            VertexConsumer consumer,
            Matrix4f mat,
            Vec3 dir,
            Vec3 right,
            Vec3 up,
            float dist,
            float radius,
            float bandWidth,
            int sides,
            int r,
            int g,
            int b,
            int a,
            Vec3 originOffset
    ) {
        if (a <= 2 || radius <= 0.05F) return;
        Vec3 centerA = originOffset.add(dir.scale(dist - bandWidth * 0.5F));
        Vec3 centerB = originOffset.add(dir.scale(dist + bandWidth * 0.5F));
        float outerR = radius * 1.12F;

        for (int i = 0; i < sides; i++) {
            float ang0 = (float) (2.0 * Math.PI * i / sides);
            float ang1 = (float) (2.0 * Math.PI * (i + 1) / sides);

            Vec3 off0 = right.scale(Mth.cos(ang0)).add(up.scale(Mth.sin(ang0)));
            Vec3 off1 = right.scale(Mth.cos(ang1)).add(up.scale(Mth.sin(ang1)));

            emitDoubleSidedQuad(consumer, mat,
                    centerA.add(off0.scale(radius)),
                    centerA.add(off1.scale(radius)),
                    centerB.add(off1.scale(outerR)),
                    centerB.add(off0.scale(outerR)),
                    r, g, b, a);
        }
    }

    private static void drawDetonationBurst(
            VertexConsumer consumer,
            Matrix4f mat,
            Vec3 center,
            float radius,
            int r,
            int g,
            int b,
            int a
    ) {
        if (a <= 2 || radius <= 0.05F) return;
        int stacks = 6;
        int slices = 10;
        for (int i = 0; i < stacks; i++) {
            float phi0 = (float) (-Math.PI * 0.5 + Math.PI * i / stacks);
            float phi1 = (float) (-Math.PI * 0.5 + Math.PI * (i + 1) / stacks);
            float y0 = Mth.sin(phi0) * radius;
            float r0 = Mth.cos(phi0) * radius;
            float y1 = Mth.sin(phi1) * radius;
            float r1 = Mth.cos(phi1) * radius;

            for (int j = 0; j < slices; j++) {
                float th0 = (float) (2.0 * Math.PI * j / slices);
                float th1 = (float) (2.0 * Math.PI * (j + 1) / slices);

                Vec3 p0 = center.add(Mth.cos(th0) * r0, y0, Mth.sin(th0) * r0);
                Vec3 p1 = center.add(Mth.cos(th1) * r0, y0, Mth.sin(th1) * r0);
                Vec3 p2 = center.add(Mth.cos(th1) * r1, y1, Mth.sin(th1) * r1);
                Vec3 p3 = center.add(Mth.cos(th0) * r1, y1, Mth.sin(th0) * r1);

                emitDoubleSidedQuad(consumer, mat, p0, p1, p2, p3, r, g, b, a);
            }
        }
    }

    private static void emitDoubleSidedQuad(
            VertexConsumer consumer,
            Matrix4f mat,
            Vec3 p0,
            Vec3 p1,
            Vec3 p2,
            Vec3 p3,
            int r,
            int g,
            int b,
            int a
    ) {
        consumer.addVertex(mat, (float) p0.x, (float) p0.y, (float) p0.z).setColor(r, g, b, a);
        consumer.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a);
        consumer.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a);
        consumer.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a);

        consumer.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a);
        consumer.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a);
        consumer.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a);
        consumer.addVertex(mat, (float) p0.x, (float) p0.y, (float) p0.z).setColor(r, g, b, a);
    }

    private static double hash01(int n) {
        int x = (n ^ 61) ^ (n >>> 16);
        x = x + (x << 3);
        x = x ^ (x >>> 4);
        x = x * 0x27d4eb2d;
        x = x ^ (x >>> 15);
        return (x & 0x7FFFFFFF) / (double) Integer.MAX_VALUE;
    }
}
