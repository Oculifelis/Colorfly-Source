package net.local.color.entity;

import net.local.color.ModItems;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import org.jetbrains.annotations.Nullable;

public class BlueflyEntity extends AbstractColorflyEntity {

    public BlueflyEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.lookControl = new ColorflyLookControl(this);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.WATER_BORDER, 16.0F);
        this.setPathfindingMalus(BlockPathTypes.COCOA, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.FENCE, -1.0F);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable net.minecraft.nbt.CompoundTag tag) {
        this.setSilent(true);
        this.ticksAnimDelay = 0;
        if (reason == MobSpawnType.BUCKET) {
            this.setFromBottle(true);
        }
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Spider.class, 10.0F, 2, 3));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Frog.class, 2.0F, 1, 1));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 1.0F, 1, 1));
        this.goalSelector.addGoal(3, new AvoidDaylightGoal(1.0));
        this.goalSelector.addGoal(4, new ColorflyOntoOrganicGoal(this, 1.0));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.capture(player, player.getItemInHand(hand), ModItems.BLUEFLY_BOTTLE)) {
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
}
