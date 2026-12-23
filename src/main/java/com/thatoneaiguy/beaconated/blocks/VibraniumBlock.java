package com.thatoneaiguy.beaconated.blocks;

import net.minecraft.block.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VibraniumBlock extends Block implements BeaconMachinery {

    public VibraniumBlock(Settings settings) {
        super(settings);
    }

    public static Map<BlockPos,Integer> BLOCK2LEVEL = new ConcurrentHashMap<>(); // stores the level at the first Vibranium Block

    public static Map<BlockPos, List<BlockPos>> BLOCK2TABLES = new ConcurrentHashMap<>(); // stores the level at the first Vibranium Block

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos blockPos, Random random) {
        super.scheduledTick(state, world, blockPos, random);
        var posKey = BLOCK2TABLES.keySet().stream().filter(pos->pos.equals(blockPos)).findAny().orElse(blockPos);
        BLOCK2TABLES.remove(posKey);
    }

    public void tick(World world, BlockPos blockPos, BlockState blockState, int intensity) {
        if (world.getTime() % 1200L == 0L) {
            BLOCK2LEVEL.clear();
            BLOCK2TABLES.clear();
        } // to not overload the memory, cleared every minute

        if (!world.getBlockTickScheduler().isQueued(blockPos,this))
            world.scheduleBlockTick(blockPos,this,5);

        var posKey = BLOCK2LEVEL.keySet().stream().filter(pos->pos.equals(blockPos)).findAny().orElse(blockPos);
        if (world.getTime() % 40L == 0L || BLOCK2LEVEL.keySet().stream().noneMatch(pos->pos.equals(blockPos)))
            BLOCK2LEVEL.put(posKey,updateLevel(world,blockPos.getX(),blockPos.getY(),blockPos.getZ()));
        var level = BLOCK2LEVEL.getOrDefault(posKey,0);

        BLOCK2TABLES.remove(posKey); // the key should be the same even tho we take the one from the other map

        if (level < 0)
            return;
        for(int x = blockPos.getX()-level; x <= blockPos.getX()+level; ++x) {
            for(int z = blockPos.getZ()-level; z <= blockPos.getZ()+level; ++z) {
                var y = blockPos.getY()+level+1;
                while (world.isInHeightLimit(y)) {
                    var currentPos = new BlockPos(x,y,z);
                    if (world.getBlockState(currentPos).isOf(this)) {
                        y++;// if block, conducts power to top machinery
                        continue;
                    }
                    if (level<=intensity && world.getBlockState(currentPos).getBlock() instanceof BeaconMachinery machinery) {
                        machinery.tick(world, currentPos, world.getBlockState(currentPos), intensity - level + 1);
                        if (world instanceof ServerWorld serverWorld && world.getTime() % 40 == 0)
                            serverWorld.spawnParticles(ParticleTypes.END_ROD,
                                    currentPos.toCenterPos().x,currentPos.toCenterPos().y,currentPos.toCenterPos().z,
                                    (intensity-level+1)*2,.5f,.5f,.5f,0f
                            );
                        break;
                    } else if (world.getBlockState(currentPos).getBlock() instanceof EnchantingTableBlock) {
                        var list = BLOCK2TABLES.getOrDefault(posKey,new ArrayList<>());
                        list.add(currentPos);
                        BLOCK2TABLES.put(posKey,list);
                        if (world instanceof ServerWorld serverWorld && world.getTime() % 40 == 0)
                            serverWorld.spawnParticles(ParticleTypes.END_ROD,
                                    currentPos.toCenterPos().x,currentPos.toCenterPos().y,currentPos.toCenterPos().z,
                                    level*2+1,.5f,.5f,.5f,0f
                            );
                        break;
                    } else break; // unknown block
                }
            }
            var list = BLOCK2TABLES.getOrDefault(posKey,new ArrayList<>());
            BLOCK2TABLES.put(posKey,list); // makes sure it's initialized
        }
    }

    private int updateLevel(World world, int x, int y, int z) {
        int i = 0;

        for(int j = 0; j <= 4; i = j++) {
            int k = y + j;
            if (world.isOutOfHeightLimit(k))
                break;

            boolean failed = true;

            check: for(int l = x - j; l <= x + j; ++l) {
                for(int m = z - j; m <= z + j; ++m) {
                    if (!(failed = world.getBlockState(new BlockPos(l, k, m)).isOf(this)))
                        break check;
                }
            }

            if (!failed)
                break;
        }

        return i;
    }
}

