package dev.visual;

import dev.visual.mixin.BlockDisplayAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Preview made of client-side block display entities: looks like real blocks, has no
 * collision and sends nothing to the server. You still place every block yourself.
 */
public final class Schematic {
    public static final String[] NAMES = {"Starter house", "Obsidian bunker", "Storage hall"};

    private record Ghost(int id, BlockPos pos, Block block) {}

    private static final List<Ghost> GHOSTS = new ArrayList<>();
    private static ClientLevel shownIn;
    private static int nextId = -100000;
    private static int rotation;
    private static int selected = -1;
    private static BlockPos origin;

    public static void show(int index) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Direction facing = mc.player.getDirection();
        rotation = switch (facing) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
        selected = index;
        origin = mc.player.blockPosition().relative(facing, 3);
        build();

        Map<String, Integer> materials = new LinkedHashMap<>();
        for (Ghost g : GHOSTS) materials.merge(g.block().getName().getString(), 1, Integer::sum);
        mc.player.displayClientMessage(Component.literal(NAMES[index] + " needs: " + materials), false);
    }

    public static void rotate() {
        if (selected < 0) return;
        rotation = (rotation + 1) % 4;
        build();
    }

    public static void clear() {
        remove();
        selected = -1;
    }

    /** Hides each ghost once a real block is placed there. */
    public static void tick(Minecraft mc) {
        if (mc.level != shownIn) {
            GHOSTS.clear();
            selected = -1;
            shownIn = mc.level;
            return;
        }
        if (mc.level == null) return;
        GHOSTS.removeIf(g -> {
            if (!mc.level.getBlockState(g.pos()).is(g.block())) return false;
            mc.level.removeEntity(g.id(), Entity.RemovalReason.DISCARDED);
            return true;
        });
    }

    private static void remove() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && level == shownIn) {
            for (Ghost g : GHOSTS) level.removeEntity(g.id(), Entity.RemovalReason.DISCARDED);
        }
        GHOSTS.clear();
    }

    private static void build() {
        remove();
        shownIn = Minecraft.getInstance().level;
        switch (selected) {
            case 0 -> house();
            case 1 -> bunker();
            default -> storage();
        }
    }

    /** x = right, y = up, z = forward from the front-middle of the base. */
    private static void add(int x, int y, int z, Block block) {
        int dx, dz;
        switch (rotation) {
            case 1 -> { dx = z; dz = x; }
            case 2 -> { dx = -x; dz = z; }
            case 3 -> { dx = -z; dz = -x; }
            default -> { dx = x; dz = -z; }
        }
        BlockPos pos = origin.offset(dx, y, dz);
        Display.BlockDisplay e = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, shownIn);
        int id = nextId--;
        e.setId(id);
        e.setPos(pos.getX(), pos.getY(), pos.getZ());
        BlockState state = block.defaultBlockState();
        ((BlockDisplayAccessor) e).donutvisual$setBlockState(state);
        shownIn.addEntity(e);
        GHOSTS.add(new Ghost(id, pos, block));
    }

    /** Floor, walls, roof, with a 1x2 door in the front wall. */
    private static void shell(int half, int depth, int height, Block floor, Block wall, Block roof, Block corner) {
        for (int x = -half; x <= half; x++) {
            for (int z = 0; z < depth; z++) {
                add(x, 0, z, floor);
                add(x, height, z, roof);
                boolean edgeX = Math.abs(x) == half, edgeZ = z == 0 || z == depth - 1;
                if (!edgeX && !edgeZ) continue;
                for (int y = 1; y < height; y++) {
                    if (z == 0 && x == 0 && y <= 2) continue;
                    add(x, y, z, edgeX && edgeZ ? corner : wall);
                }
            }
        }
    }

    private static void house() {
        shell(3, 7, 4, Blocks.SPRUCE_PLANKS, Blocks.OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.OAK_LOG);
        add(-2, 1, 5, Blocks.CRAFTING_TABLE);
        add(-1, 1, 5, Blocks.FURNACE);
        add(2, 1, 5, Blocks.BARREL);
    }

    private static void bunker() {
        shell(4, 9, 5, Blocks.OBSIDIAN, Blocks.OBSIDIAN, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN);
        add(-3, 1, 7, Blocks.ENDER_CHEST);
        add(3, 1, 7, Blocks.ANVIL);
        add(0, 4, 4, Blocks.SEA_LANTERN);
    }

    private static void storage() {
        shell(5, 9, 5, Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.SMOOTH_STONE, Blocks.DEEPSLATE_BRICKS);
        for (int z = 2; z <= 6; z++) {
            for (int y = 1; y <= 3; y++) {
                add(-4, y, z, Blocks.BARREL);
                add(4, y, z, Blocks.BARREL);
            }
        }
        add(0, 4, 4, Blocks.SEA_LANTERN);
    }
}
