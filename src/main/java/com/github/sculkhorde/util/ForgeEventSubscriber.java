package com.github.sculkhorde.util;

import com.github.sculkhorde.common.advancement.ContributeTrigger;
import com.github.sculkhorde.common.block.FleshyCompostBlock;
import com.github.sculkhorde.common.effect.IPotionExpireEffect;
import com.github.sculkhorde.core.*;
import com.github.sculkhorde.core.savedata.MobProfileSavedData;
import com.github.sculkhorde.core.savedata.ModSavedData;
import com.github.sculkhorde.systems.debugger_system.DebuggerSystem;
import com.github.sculkhorde.systems.event_system.events.GhastDeploymentEvent;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.function.Predicate;


@EventBusSubscriber(modid = SculkHorde.MOD_ID)
public class ForgeEventSubscriber {

    @SubscribeEvent
    public static void WorldLoadEvent(LevelEvent.Load event)
    {
        //BlockInfestationSystem.explicitInfectableBlockEntityBlocks.addEntry(0, Blocks.CRAFTING_TABLE, ModBlocks.INFESTED_CRAFTING_TABLE_BLOCK.get().defaultBlockState());
    }


    /**
     * Gets Called Every tick when a world is running.
     * @param event The event with all the details
     */
    @SubscribeEvent
    public static void WorldTickEvent(LevelTickEvent.Post event)
    {
        // If we are on client, or we are not in the overworld, return
        if(event.getLevel().isClientSide() || false || !event.getLevel().equals(ServerLifecycleHooks.getCurrentServer().overworld()))
        {
            return;
        }

        if(SculkHorde.gravemind == null)
        {
            ModSavedData.initializeData();
            return;
        }

        if(!SculkHorde.gravemind.isWorldFullyLoaded)
        {
            SculkHorde.gravemind.isWorldFullyLoaded = true;
        }

        SculkHorde.gravemind.serverTick();
    }


    @SubscribeEvent
    public static void ServerTickEvent(ServerTickEvent.Post event)
    {
        // If we are on client, or we are not in the overworld, return
        if(false)
        {
            return;
        }

        if(SculkHorde.gravemind == null)
        {
            //ModSavedData.InitializeData();
        }
    }

    @SubscribeEvent
    public static void onLivingEntityDeathEvent(LivingDeathEvent event)
    {
        if(event.getEntity().level().isClientSide())
        {
            return;
        }

        if(EntityUtil.isLivingEntityOnOurTeam(event.getEntity()))
        {
            ModSavedData.getSaveData().reportDeath((ServerLevel) event.getEntity().level(), event.getEntity().blockPosition());
            ModSavedData.getSaveData().addHostileToMemory(event.getEntity().getLastHurtByMob());

            if(event.getEntity().getLastHurtByMob() instanceof Mob mob)
            {
                MobProfileSavedData.MobProfileEntry mobProfile = MobProfileUtil.getOrCreateMobProfile(mob);
                mobProfile.incrementSculkHordeKills();
                // 25% chance to summon a ghast deployment
                if(mob.getRandom().nextIntBetweenInclusive(1,4) == 1)
                {
                    GhastDeploymentEvent.trySendGhastDepolymentEvent(mob);
                }

            }

            SculkHorde.statisticsData.incrementTotalUnitDeaths();
            SculkHorde.statisticsData.addTotalMassRemovedFromHorde((int) event.getEntity().getMaxHealth());
            return;

        }

        Entity killerEntity = event.getSource().getEntity();
        if(killerEntity instanceof LivingEntity killerLivingEntity)
        {
            if(EntityUtil.isLivingEntityOnOurTeam(killerLivingEntity))
            {
                FleshyCompostBlock.placeBlock(event.getEntity());
            }
        }

        // If a player kills an entity (That is not sculk)
        if(killerEntity instanceof ServerPlayer player)
        {
            if(EntityUtil.isLivingEntityOnOurTeam(event.getEntity()))
            {
                return;
            }

            InventoryUtil.repairIHealthRepairableItemStacks(player.getInventory(), (int) event.getEntity().getMaxHealth());
        }

    }

    @SubscribeEvent
    public static void onPotionExpireEvent(MobEffectEvent.Expired event)
    {
        if(event.getEntity().level().isClientSide() || SculkHorde.gravemind == null)
        {
            return;
        }

        MobEffectInstance effectInstance = event.getEffectInstance();

        if(effectInstance == null)
        {
            return;
        }

        if(effectInstance.getEffect().value() instanceof IPotionExpireEffect iPotionExpireEffect)
        {
            iPotionExpireEffect.onPotionExpire(event);
        }
    }

    @SubscribeEvent
    public static void OnLivingDamageEvent(LivingDamageEvent.Post event)
    {


        // Get Item being used to attack
        ItemStack itemStack = ItemStack.EMPTY;
        Entity damagerDealer = event.getSource().getEntity();
        LivingEntity damageReceiver = event.getEntity();

        if(EntityUtil.isLivingEntityOnOurTeam(damageReceiver) && damagerDealer instanceof LivingEntity livingEntity)
        {
            ModSavedData.getSaveData().addHostileToMemory(livingEntity);
        }

        // Sculk Sweeper Sword Repair System
        // Ensure it's a direct attack (melee strike, not projectile/indirect)
        if (damagerDealer instanceof LivingEntity attackingEntity && event.getSource().getDirectEntity() == attackingEntity)
        {
            itemStack = attackingEntity.getMainHandItem();
            if (itemStack.is(ModItems.SCULK_SWEEPER_SWORD.get()) && EntityUtil.isLivingEntityOnOurTeam(damageReceiver))
            {
                int repairAmount = Math.round(event.getNewDamage());
                if (repairAmount > 0)
                {
                    // Offset by +1 so vanilla's attack durability cost doesn't undo the repair
                    itemStack.setDamageValue(Math.max(0, itemStack.getDamageValue() - (repairAmount + 1)));
                }
            }
        }

        // Player Entity Debugging System
        if(damagerDealer instanceof Player player)
        {
            if(DebuggerSystem.entityDebuggerModule != null && DebuggerSystem.entityDebuggerModule.isDebuggingEnabled() &&
                    player.isCreative() && player.getMainHandItem().isEmpty() && damageReceiver instanceof Mob mob)
            {
                if (DebuggerSystem.entityDebuggerModule.isMobBeingDebugged(mob))
                {
                    DebuggerSystem.entityDebuggerModule.removeMobFromDebug(mob);
                }
                else
                {
                    DebuggerSystem.entityDebuggerModule.addMobToDebug(mob);
                }
            }
        }
    }

    public static void checkAndApplyIllamentsToPlayer(Player player)
    {
        if(player == null || EntityUtil.isInvalidTargetForSculkHorde(player) || player.isDeadOrDying())
        {
            return;
        }

        ItemStack mainHandItem = player.getMainHandItem();
        ItemStack offHandItem = player.getOffhandItem();
        if(mainHandItem.is(ModItems.ANGEL_OF_REAPING_SOUL.get()) || offHandItem.is(ModItems.ANGEL_OF_REAPING_SOUL.get()))
        {
            player.setTicksFrozen(player.getTicksFrozen() + 2);
            player.causeFoodExhaustion(0.2F);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event)
    {
        if(event.getEntity().level().isClientSide())
        {
            return;
        }

        checkAndApplyIllamentsToPlayer(event.getEntity());

        if(event.getEntity().tickCount % 20 == 0)
        {
            AdvancementUtil.advancementHandlingTick((ServerLevel) event.getEntity().level());
        }
    }

    @SubscribeEvent
    public static void onPlayerLogIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        if(event.getEntity().level().isClientSide())
        {
            return;
        }

        if(SculkHorde.contributionHandler.isContributor((ServerPlayer) event.getEntity()) && !SculkHorde.contributionHandler.doesPlayerHaveContributionAdvancement((ServerPlayer) event.getEntity()))
        {
            AdvancementUtil.giveAdvancementToPlayer((ServerPlayer) event.getEntity(), ContributeTrigger.INSTANCE);
            SculkHorde.contributionHandler.givePlayerCoinOfContribution(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event)
    {
        if(PlayerProfileHandler.isPlayerActiveVessel(event.getEntity()))
        {
            MobEffectInstance effectInstance = new MobEffectInstance(ModMobEffects.SCULK_VESSEL, Integer.MAX_VALUE);
            event.getEntity().addEffect(effectInstance);
            if(!TeamUtil.isOnSculkHordeTeam(event.getEntity()))
            {
                TeamUtil.joinSculkHordeTeam(event.getEntity());
            }
        }
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event)
    {
        if (event.getLeft().is(ModItems.SCULK_SWEEPER_SWORD.get()))
        {
            ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(event.getRight());
            for (Holder<Enchantment> holder : enchantments.keySet())
            {
                if (holder.is(Enchantments.MENDING))
                {
                    event.setCanceled(true); // Turns the anvil output slot to a red cross
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevelEvent(EntityJoinLevelEvent event)
    {
        if(event.getLevel().isClientSide())
        {
            return;
        }
        if(event.getEntity() instanceof LivingEntity livingEntity)
        {
            // If we spawn a sculk horde mob, and it does not already have a team, add it to the sculk horde team.
            if(EntityUtil.hasSculkEntityTag(livingEntity) && livingEntity.getTeam() == null)
            {
                TeamUtil.joinSculkHordeTeam(livingEntity);
            }
            // If its a mob, make it attack the sculk horde by default if configured
            else if(event.getEntity() instanceof Mob mob)
            {
                if(!EntityUtil.isInvalidTargetForSculkHorde(mob) && mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
                {
                    mob.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(mob, LivingEntity.class, true, shouldEntitiesAttackTheSculkHorde));
                }
            }
            // If its an animal make it run from sculk horde if configured
            if(event.getEntity() instanceof Animal animal)
            {
                if(!EntityUtil.isISculkSmartEntity.test(animal) && !EntityUtil.isLivingEntityOnOurTeamOrAlly(animal))
                {
                    animal.targetSelector.addGoal(0, new AvoidEntityGoal<LivingEntity>(animal, LivingEntity.class, 6.0F, 1.0F, 1.2F, shouldEntitiesAvoidTheSculkHorde));
                }
            }
            // If its a villager, have it run from the sculk horde if configured
            if(event.getEntity() instanceof Villager villager)
            {
                if(!EntityUtil.isISculkSmartEntity.test(villager) && !EntityUtil.isLivingEntityOnOurTeamOrAlly(villager))
                {
                    villager.targetSelector.addGoal(0, new AvoidEntityGoal<LivingEntity>(villager, LivingEntity.class, 6.0F, 1.0F, 1.2F, shouldEntitiesAvoidTheSculkHorde));
                }
            }
        }


    }

    public static Predicate<LivingEntity> shouldEntitiesAttackTheSculkHorde = (e) ->
    {
        return ModConfig.SERVER.should_all_other_mobs_attack_the_sculk_horde.get() && EntityUtil.isLivingEntityOnOurTeam(e);
    };

    public static Predicate<LivingEntity> shouldEntitiesAvoidTheSculkHorde = (e) ->
    {
        return ModConfig.SERVER.should_animals_and_villagers_avoid_the_sculk_horde.get() && EntityUtil.isLivingEntityOnOurTeam(e);
    };
}
