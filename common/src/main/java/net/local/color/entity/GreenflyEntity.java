package net.local.color.entity;

import net.local.color.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class GreenflyEntity extends AbstractColorflyEntity {
    private int ticksSinceStateChange;

    public GreenflyEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.lookControl = new ColorflyLookControl(this);
        this.moveControl = new FlyingMoveControl(this, 0, true);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 16.0F);
        this.setPathfindingMalus(PathType.COCOA, -1.0F);
        this.setPathfindingMalus(PathType.FENCE, -1.0F);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        this.setSilent(true);
        this.ticksSinceStateChange = 0;
        this.ticksAnimDelay = 0;
        if (reason == EntitySpawnReason.BUCKET) {
            this.setFromBottle(true);
        }
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Spider.class, 10.0F, 2, 3));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Frog.class, 2.0F, 1, 1));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 1.0F, 1, 1));
        this.goalSelector.addGoal(3, new AvoidDaylightGoal(1.0));
        this.goalSelector.addGoal(4, new ColorflyOntoOrganicGoal(this, 1.0));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.capture(player, player.getItemInHand(hand), ModItems.GREENFLY_BOTTLE)) {
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level) {
            @Override
            public boolean isStableDestination(BlockPos pos) {
                return !this.level.getBlockState(pos.below()).isAir();
            }
        };
        nav.getNodeEvaluator().setCanPassDoors(false);
        nav.setCanFloat(true);
        nav.setCanOpenDoors(true);
        return nav;
    }

    private void stateControl() {
        if (!this.navigation.isDone()
                && this.onGround()
                && !this.level().getBlockState(this.blockPosition().below()).isAir()
                && this.ticksSinceStateChange > this.random.nextInt(100 - 5) + 5) {
            this.ticksSinceStateChange = 0;
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x, -0.15, v.z);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        // The original greenfly runs the shared blink step and then a faster one of its own each tick.
        super.customServerAiStep(level);
        this.blinkTick(3);
        this.stateControl();
        ++this.ticksSinceStateChange;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 motion = this.getDeltaMovement();
        if (!this.inCobweb() && !this.onGround() && motion.y < -0.10) {
            this.setDeltaMovement(motion.multiply(1.0, 0.6, 1.0));
        }
    }
}
