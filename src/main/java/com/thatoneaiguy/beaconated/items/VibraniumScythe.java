package com.thatoneaiguy.beaconated.items;

import com.mojang.serialization.MapCodec;
import com.thatoneaiguy.beaconated.Beaconated;
import com.thatoneaiguy.beaconated.init.BeaconatedEffects;
import com.thatoneaiguy.beaconated.init.BeaconatedEnchantments;
import com.thatoneaiguy.beaconated.init.BeaconatedItems;
import com.thatoneaiguy.beaconated.mixin.accessor.ClientPlayerEntityAccessor;
import com.thatoneaiguy.beaconated.network.ItemJugglingTargetPayload;
import com.thatoneaiguy.beaconated.network.ReapingTargetPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttackRangeComponent;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;

public class VibraniumScythe extends Item {

    public VibraniumScythe(Item.Settings settings) {
        super(settings.maxDamage(ToolMaterial.NETHERITE.durability()).repairable(BeaconatedItems.VIBRANIUM_INGOT).enchantable(40));
    }

    @Override
    public boolean canMine(ItemStack stack, BlockState state, World world, BlockPos pos, LivingEntity user) {
        return !(state.getBlock() instanceof CropBlock crop && !crop.isMature(state));
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user.getItemCooldownManager().isCoolingDown(user.getStackInHand(hand)))
            return ActionResult.PASS;
        if (user instanceof ClientPlayerEntity clientPlayer && user.isMainPlayer()) {
            var hit = getReapingTarget(clientPlayer);
            var box = (
                    hit instanceof EntityHitResult entityHit ?
                            entityHit.getEntity().getBoundingBox() :
                            user.getBoundingBox().offset(hit.getPos().subtract(user.getEntityPos()))
            ).expand(1.5, .5, 1.5);

            List<Entity> list = world.getNonSpectatingEntities(Entity.class, box);
            if (ClientPlayNetworking.canSend(ReapingTargetPayload.ID))
                ClientPlayNetworking.send(
                        new ReapingTargetPayload(
                                list.stream()
                                        .filter(entity->hit.getPos().distanceTo(entity.getEntityPos())-(entity.getWidth()/2)<=1.5)
                                        .map(Entity::getUuid)
                                        .toList(),
                                hand
                        )
                );
            world.playSound(null, user.getX(), user.getY(), user.getZ(), Beaconated.ITEM_SCYTHE_SLASH, user.getSoundCategory(), .75f, 1.25f);
            user.getItemCooldownManager().set(user.getStackInHand(hand),15);
            user.resetTicksSinceLastAttack();
        }
        return ActionResult.SUCCESS;
    }

    // called when the Reaping payload is received
    public void useServer(ServerWorld world, ServerPlayerEntity user, Hand hand, Collection<UUID> entities) {
        if (user.getItemCooldownManager().isCoolingDown(user.getStackInHand(hand)))
            return;

        var cooldown = 15;

        for (Entity entity : entities.stream().map(world::getEntity).toList()) {
            if (entity == null)
                continue;
            if (!(entity instanceof LivingEntity || entity instanceof ItemEntity))
                continue;
            if (entity == user || user.isTeammate(entity) || entity instanceof ArmorStandEntity && ((ArmorStandEntity)entity).isMarker())
                continue;
            if (entity.distanceTo(user)>user.getEntityInteractionRange()*2)
                continue;

            if (entity instanceof ItemEntity item) {
                var juggling = EnchantmentHelper.getLevel(
                        world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).streamEntries()// im too lazy to learn the new enchantment system
                                .filter(ref->ref.matchesKey(BeaconatedEnchantments.JUGGLING)).findAny().orElse(null),
                        user.getStackInHand(hand));
                if (juggling>0 && !item.isOnGround())
                    if (this.juggleItem(world,item,user,juggling)) {
                        if (!user.hasStatusEffect(BeaconatedEffects.SOLIDIFIED_HEART))
                            cooldown+=5;
                        continue;
                    }
                item.resetPickupDelay();
                item.onPlayerCollision(user);

                if (item.isRemoved())
                    continue;

                this.applyReversedKnockBack(item,user);
                for (ServerPlayerEntity nearby : world.getPlayers()) {
                    if (nearby.distanceTo(item) > 16)
                        continue;

                    if (ServerPlayNetworking.canSend(nearby, ItemJugglingTargetPayload.ID))
                        ServerPlayNetworking.send(nearby, new ItemJugglingTargetPayload(item.getUuid(),item.getEntityPos(),item.getVelocity()));
                }

                continue;
            }
            this.applyReversedKnockBack(entity,user);
            if (entity instanceof MobEntity mob)
                mob.getNavigation().stop();
        }
        world.playSound(null, user.getX(), user.getY(), user.getZ(), Beaconated.ITEM_SCYTHE_SLASH, user.getSoundCategory(), .75f, 1.25f);
        double d = -MathHelper.sin(user.getYaw() * (float) (Math.PI / 180.0));
        double e = MathHelper.cos(user.getYaw() * (float) (Math.PI / 180.0));
        world.spawnParticles(ParticleTypes.SWEEP_ATTACK, user.getX() + d, user.getBodyY(0.5), user.getZ() + e, 0, d, 0.0, e, 0.0);

        user.getItemCooldownManager().set(user.getStackInHand(hand),cooldown);
        user.resetTicksSinceLastAttack();
    }

    protected HitResult getReapingTarget(ClientPlayerEntity clientPlayer) {
        var hitResult = raycast(clientPlayer);
        if (hitResult.getType() == HitResult.Type.MISS)
            return clientPlayer.raycast(2,0,false);
        return hitResult;
    }

    public HitResult raycast(ClientPlayerEntity clientPlayer) {
        ItemStack itemStack = clientPlayer.getActiveOrMainHandStack();

        AttackRangeComponent attackRangeComponent = itemStack.get(DataComponentTypes.ATTACK_RANGE);
        double d = clientPlayer.getBlockInteractionRange();
        HitResult hitResult = null;
        if (attackRangeComponent != null) {
            hitResult = attackRangeComponent.getHitResult(clientPlayer, (float) 0, EntityPredicates.EXCEPT_SPECTATOR);
            if (hitResult instanceof BlockHitResult) {
                hitResult = ClientPlayerEntityAccessor.beaconated$checkCrosshairTargetRange(hitResult, clientPlayer.getCameraPosVec(0f), d*2);
            }
        }
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            double e = clientPlayer.getEntityInteractionRange();
            hitResult = getCrosshairTarget(clientPlayer, d*2, e*2);
        }
        return hitResult;
    }

    protected static HitResult getCrosshairTarget(Entity cameraEntity, double blockInteractionRange, double entityInteractionRange) {
        double d = Math.max(blockInteractionRange, entityInteractionRange);
        double e = MathHelper.square(d);
        Vec3d vec3d = cameraEntity.getCameraPosVec((float) 0.0);
        HitResult hitResult = cameraEntity.raycast(d, (float) 0.0, false);
        double f = hitResult.getPos().squaredDistanceTo(vec3d);
        if (hitResult.getType() != HitResult.Type.MISS) {
            e = f;
            d = Math.sqrt(e);
        }

        Vec3d vec3d2 = cameraEntity.getRotationVec((float) 0.0);
        Vec3d vec3d3 = vec3d.add(vec3d2.x * d, vec3d2.y * d, vec3d2.z * d);
        Box box = cameraEntity.getBoundingBox().stretch(vec3d2.multiply(d)).expand(1.0, 1.0, 1.0);
        EntityHitResult entityHitResult = ProjectileUtil.raycast(cameraEntity, vec3d, vec3d3, box, EntityPredicates.EXCEPT_SPECTATOR, e);
        return entityHitResult != null && entityHitResult.getPos().squaredDistanceTo(vec3d) < f
                ? ClientPlayerEntityAccessor.beaconated$checkCrosshairTargetRange(entityHitResult, vec3d, entityInteractionRange)
                : ClientPlayerEntityAccessor.beaconated$checkCrosshairTargetRange(hitResult, vec3d, blockInteractionRange);
    }

    public boolean juggleItem(ServerWorld world, ItemEntity item, PlayerEntity user, int level) {
        List<LivingEntity> list = world.getNonSpectatingEntities(LivingEntity.class,user.getBoundingBox().expand(4*level,4*level,4*level));
        var target = list.stream().filter(living -> living.isAlive() && !user.isTeammate(living) && user.distanceTo(living)<=8*level)
                .sorted((e1,e2)-> e1==e2?0:world.getRandom().nextInt())
                .sorted((e1,e2)->getWeight(e1)-getWeight(e2))
                .findAny().orElse(null);
        if (target != null) {
            item.setPickupDelay(60);
            item.setVelocity(0,0.6,0);
            item.teleportTo(
                    new TeleportTarget(world,target.getEntityPos().add(0,target.getHeight(),0),item.getVelocity(),
                            item.getYaw(),item.getPitch(), TeleportTarget.NO_OP)
            );
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (player.distanceTo(item) > 32*level)
                    continue;
                if (ServerPlayNetworking.canSend(player, ItemJugglingTargetPayload.ID))
                    ServerPlayNetworking.send(player,
                            new ItemJugglingTargetPayload(item.getUuid(), target.getEntityPos().add(0,target.getHeight(),0),item.getVelocity())
                    );
            }
            target.damage(world, user.getDamageSources().playerAttack(user), MathHelper.sqrt(
                    item.getStack().getCount() * (64f / item.getStack().getMaxCount())
                    )*1.25f
            );
            world.playSound(null, user.getX(), user.getY(), user.getZ(), Beaconated.VIBRANIUM_BLOCK_PLACE, user.getSoundCategory(), 1.5f, 3);

            return true;
        }
        return false;
    }

    protected int getWeight(LivingEntity entity) {
        return (int)(entity.getMaxHealth()-entity.getHealth())-(BeaconatedItems.VIBRANIUM_PENDANT.equipped(entity)?8:0)+entity.hurtTime*4;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        return Items.NETHERITE_HOE.useOnBlock(context);
    }

    public double getAttributeAddition(RegistryEntry<EntityAttribute> attribute, LivingEntity entity) {
        if (!entity.hasStatusEffect(BeaconatedEffects.SOLIDIFIED_HEART))
            return 0;
        if (attribute == EntityAttributes.ENTITY_INTERACTION_RANGE)
            return -.5;
        if (attribute == EntityAttributes.ATTACK_SPEED)
            return .3;
        return 0;
    }

    public void applyReversedKnockBack(Entity target, Entity attacker) {
        Vec3d attackerPos = attacker.getEntityPos();
        Vec3d targetPos = target.getEntityPos();
        double xDiff = targetPos.x - attackerPos.x;
        double yDiff = targetPos.y - attackerPos.y;
        double zDiff = targetPos.z - attackerPos.z;
        double distance = Math.sqrt(xDiff * xDiff + yDiff * yDiff + zDiff * zDiff);

        double maxReach = attacker instanceof PlayerEntity player ? player.getEntityInteractionRange() : 3;
        double maxStrength = 0.8;
        double strength = Math.clamp(maxStrength * (distance / maxReach), .2, .8);

        target.setVelocity(0, 0, 0);

        double xKnockBack = xDiff * strength;
        double yKnockBack = yDiff * strength;
        double zKnockBack = zDiff * strength;

        if (target instanceof LivingEntity living && (strength *= 1 - living.getAttributeValue(EntityAttributes.KNOCKBACK_RESISTANCE)) <= 0)
            return;

        target.velocityDirty = true;
        Vec3d vel = target.getVelocity();
        Vec3d knockback = new Vec3d(xKnockBack, yKnockBack, zKnockBack).normalize().multiply(1.5f).multiply(strength);
        target.setVelocity(vel.x - knockback.x, vel.y - knockback.y, vel.z - knockback.z);
    }

    public record Pendant() implements AttributeModifiersComponent.Display {
        public static final Pendant INSTANCE = new Pendant();
        public static final MapCodec<Pendant> CODEC = MapCodec.unit(INSTANCE);
        public static final PacketCodec<RegistryByteBuf, Pendant> PACKET_CODEC = PacketCodec.unit(INSTANCE);

        @java.lang.Override
        public Type getType() {
            return Type.BEACONATED_PENDANT;
        }

        @java.lang.Override
        public void addTooltip(
                Consumer<Text> textConsumer, @Nullable PlayerEntity player, RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier modifier
        ) {
            double base = modifier.value();
            if (modifier.id().getPath().contains("base") && player != null)
                for (RegistryEntry<EntityAttribute> entry : Registries.ATTRIBUTE.streamEntries().toList()) {
                    if (modifier.id().getPath().contains(entry.getKey().map(RegistryKey::getValue).map(Identifier::getPath).orElse("none")))
                        base += Optional.ofNullable(player.getAttributeInstance(entry)).map(EntityAttributeInstance::getBaseValue).orElse(0d);
                }

            double value;
            if (modifier.operation() == EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    || modifier.operation() == EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                value = base * 100.0;
            else if (attribute.value() == EntityAttributes.KNOCKBACK_RESISTANCE)
                value = base * 10.0;
            else
                value = base;

            var addition = player == null ? 0 : BeaconatedItems.VIBRANIUM_SCYTHE.getAttributeAddition(attribute,player);

            if (modifier.id().getPath().contains("base")) {
                textConsumer.accept(
                        ScreenTexts.space()
                                .append(
                                        Text.translatable(
                                                "attribute.modifier.equals." + modifier.operation().getId(),
                                                appendPendant(AttributeModifiersComponent.DECIMAL_FORMAT.format(value),addition),
                                                Text.translatable(attribute.value().getTranslationKey())
                                        )
                                )
                                .formatted(Formatting.DARK_GREEN)
                );
            } else if (base > 0) {
                textConsumer.accept(
                        Text.translatable(
                                        "attribute.modifier.plus." + modifier.operation().getId(),
                                        appendPendant(AttributeModifiersComponent.DECIMAL_FORMAT.format(value),addition),
                                        Text.translatable(attribute.value().getTranslationKey())
                                )
                                .formatted(attribute.value().getFormatting(true))
                );
            } else if (base < 0) {
                textConsumer.accept(
                        Text.translatable(
                                        "attribute.modifier.take." + modifier.operation().getId(),
                                        appendPendant(AttributeModifiersComponent.DECIMAL_FORMAT.format(-value),addition),
                                        Text.translatable(attribute.value().getTranslationKey())
                                )
                                .formatted(attribute.value().getFormatting(false))
                );
            }
        }

        public Text appendPendant(String original, double addition) {
            if (addition == 0)
                return Text.literal(original);
            return Text.literal(original)
                    .append(ScreenTexts.space())
                    .append(Text.translatable(
                                    addition > 0 ? "attribute.modifier.pendant_addition" : "attribute.modifier.pendant_substraction",
                                    AttributeModifiersComponent.DECIMAL_FORMAT.format(Math.abs(addition))
                            ).formatted(addition > 0 ? Formatting.YELLOW : Formatting.RED)
                    );
        }
    }
}
