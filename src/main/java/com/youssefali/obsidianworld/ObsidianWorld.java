package com.youssefali.obsidianworld;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class ObsidianWorld implements ModInitializer {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ObsidianConfig config;

    @Override
    public void onInitialize() {
        config = loadConfig();
        ServerChunkEvents.CHUNK_LOAD.register(ObsidianWorld::replaceChunk);
    }

    private static void replaceChunk(ServerWorld world, WorldChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int x = chunkPos.getStartX(); x <= chunkPos.getEndX(); x++) {
            for (int z = chunkPos.getStartZ(); z <= chunkPos.getEndZ(); z++) {
                for (int y = world.getBottomY(); y < world.getTopY(); y++) {
                    pos.set(x, y, z);
                    BlockState state = chunk.getBlockState(pos);
                    if (shouldReplace(world, pos, state)) {
                        world.setBlockState(pos, Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_LISTENERS);
                    }
                }
            }
        }
    }

    private static boolean shouldReplace(ServerWorld world, BlockPos pos, BlockState state) {
        RegistryKey<World> dimension = world.getRegistryKey();

        if (dimension == World.OVERWORLD && !config.replaceOverworld) return false;
        if (dimension == World.NETHER && !config.replaceNether) return false;
        if (dimension == World.END && !config.replaceEnd) return false;

        Block block = state.getBlock();
        if (block == Blocks.AIR || block == Blocks.CAVE_AIR || block == Blocks.VOID_AIR) return false;
        if (block == Blocks.OBSIDIAN || block == Blocks.CRAFTING_TABLE) return false;
        if (block == Blocks.ENDER_CHEST) return false;
        if (isProtectedBlock(block)) return false;

        if (dimension == World.END) {
            if (config.protectEndPortal && isEndPortalBlock(block)) return false;
            if (config.protectEndCrystals && block == Blocks.BEDROCK) return false;
            if (config.protectDragonIsland && isDragonIsland(pos)) return false;
        }

        return true;
    }

    private static boolean isProtectedBlock(Block block) {
        return block instanceof BedBlock
                || block == Blocks.SPAWNER
                || block == Blocks.BELL
                || block == Blocks.BEE_NEST
                || block == Blocks.BEEHIVE
                || block == Blocks.CHEST
                || block == Blocks.TRAPPED_CHEST
                || block == Blocks.BARREL
                || block == Blocks.END_PORTAL
                || block == Blocks.END_PORTAL_FRAME
                || block == Blocks.END_GATEWAY
                || block == Blocks.BEDROCK;
    }

    private static boolean isEndPortalBlock(Block block) {
        return block == Blocks.END_PORTAL
                || block == Blocks.END_PORTAL_FRAME
                || block == Blocks.END_GATEWAY;
    }

    private static boolean isDragonIsland(BlockPos pos) {
        return pos.getX() >= -256 && pos.getX() <= 256
                && pos.getZ() >= -256 && pos.getZ() <= 256;
    }

    private static ObsidianConfig loadConfig() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("obsidian-world.json");
        try {
            if (Files.exists(path)) {
                return GSON.fromJson(Files.readString(path), ObsidianConfig.class);
            }
            ObsidianConfig defaults = new ObsidianConfig();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(defaults));
            return defaults;
        } catch (Exception exception) {
            throw new RuntimeException("Could not load obsidian-world.json", exception);
        }
    }

    public static ObsidianConfig getConfig() {
        return config;
    }
}
