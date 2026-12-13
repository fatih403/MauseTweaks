package dev.lunyx.mausetweaks;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MauseTweaks implements DedicatedServerModInitializer {
    private static final double REACH = 3.0;
    private static final Set<UUID> ENABLED_PLAYERS = ConcurrentHashMap.newKeySet();

    @Override
    public void onInitializeServer() {
        PayloadTypeRegistry.playC2S().register(TogglePayload.ID, TogglePayload.CODEC);

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                ENABLED_PLAYERS.remove(handler.player.getUuid()));

        ServerPlayNetworking.registerGlobalReceiver(TogglePayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                UUID playerId = context.player().getUuid();
                if (payload.enabled()) {
                    ENABLED_PLAYERS.add(playerId);
                } else {
                    ENABLED_PLAYERS.remove(playerId);
                }
            });
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (!(player instanceof ServerPlayerEntity attacker)
                    || !ENABLED_PLAYERS.contains(attacker.getUuid())
                    || attacker.isSpectator()
                    || !world.getBlockState(pos).isOf(Blocks.COBWEB)) {
                return ActionResult.PASS;
            }

            Vec3d eye = attacker.getEyePos();
            Vec3d look = attacker.getRotationVec(1.0F);
            Vec3d end = eye.add(look.multiply(REACH));

            HitResult wall = world.raycast(new RaycastContext(eye, end,
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE, attacker));

            if (wall.getType() != HitResult.Type.MISS) {
                end = wall.getPos();
            }

            Box area = attacker.getBoundingBox()
                    .stretch(look.multiply(REACH)).expand(1.0);

            EntityHitResult hit = ProjectileUtil.raycast(attacker, eye, end, area,
                    entity -> entity instanceof LivingEntity
                            && !(entity instanceof ArmorStandEntity)
                            && !entity.isSpectator()
                            && entity.canHit(),
                    eye.squaredDistanceTo(end));

            if (hit == null) {
                return ActionResult.PASS;
            }

            attacker.attack(hit.getEntity());
            return ActionResult.FAIL;
        });
    }
}
