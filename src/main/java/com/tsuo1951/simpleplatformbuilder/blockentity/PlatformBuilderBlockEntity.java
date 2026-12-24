package com.tsuo1951.simpleplatformbuilder.blockentity;

import com.tsuo1951.simpleplatformbuilder.builder.RepeatPlan;
import com.tsuo1951.simpleplatformbuilder.builder.AdjacentMaterials;
import com.tsuo1951.simpleplatformbuilder.builder.BuildPass;
import com.tsuo1951.simpleplatformbuilder.builder.PlatformBuildTask;
import com.tsuo1951.simpleplatformbuilder.menu.PlatformBuilderMenu;
import com.tsuo1951.simpleplatformbuilder.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public final class PlatformBuilderBlockEntity extends BlockEntity implements MenuProvider {
    public enum Status {
        READY, NO_MATERIAL, RUNNING, NEED_MAIN, NEED_EDGE, CHUNK, ENTITY, DENIED, OUTSIDE, PAUSED, DONE;

        public boolean active() {
            return this == RUNNING || this == NEED_MAIN || this == NEED_EDGE || this == CHUNK || this == ENTITY;
        }
    }

    private int sizeX = 11, sizeZ = 11;
    private Item main = Items.AIR, edge = Items.AIR;
    private PlatformBuildTask task;
    private RepeatPlan plan = RepeatPlan.SINGLE;

    public RepeatPlan plan() { return plan; }

    public void adjustRepeat(int field, int delta) {
        if (!editable() || field < 0 || field >= RepeatPlan.FIELDS) return;
        reset();
        plan = plan.adjust(field, delta);
        setChanged();
    }
    private Status status = Status.READY;
    private int cooldown;

    public PlatformBuilderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PLATFORM_BUILDER.get(), pos, state);
    }

    public int sizeX() { return sizeX; }
    public int sizeZ() { return sizeZ; }
    public Item main() { return main; }
    public Item edge() { return edge; }
    public int cursor() { return task == null ? 0 : task.cursor(); }
    public int placed() { return task == null ? 0 : task.placed(); }
    public Status status() { return status; }
    public boolean editable() { return task == null || status == Status.DONE; }

    public void resize(int dx, int dz) {
        if (!editable()) return;
        reset();
        sizeX = Mth.clamp(sizeX + dx, 1, PlatformBuildTask.MAX_SIZE);
        sizeZ = Mth.clamp(sizeZ + dz, 1, PlatformBuildTask.MAX_SIZE);
        setChanged();
    }

    public void cycle(boolean border, int delta) {
        if (!editable() || !(level instanceof ServerLevel server)) return;
        reset();
        List<Item> options = new AdjacentMaterials(server, worldPosition).choices();
        if (border) options.add(0, Items.AIR);
        if (options.isEmpty()) {
            status = Status.NO_MATERIAL;
            return;
        }
        int current = options.indexOf(border ? edge : main);
        if (current < 0) current = delta > 0 ? -1 : 0;
        Item chosen = options.get(Math.floorMod(current + delta, options.size()));
        if (border) edge = chosen;
        else main = chosen;
        setChanged();
    }

    public void start() {
        if (status.active() || !(level instanceof ServerLevel server)) return;
        if (status == Status.DONE) reset();
        if (task == null) {
            int base = worldPosition.getY() - 1;
            int top = base + plan.repeatY() - 1;
            if (base < server.getMinBuildHeight() || top >= server.getMaxBuildHeight()) {
                status = Status.OUTSIDE;
                return;
            }
            if (main == Items.AIR) {
                List<Item> choices = new AdjacentMaterials(server, worldPosition).choices();
                if (choices.isEmpty()) {
                    status = Status.NO_MATERIAL;
                    return;
                }
                main = choices.get(0);
            }
            task = new PlatformBuildTask(sizeX, sizeZ, plan, 0, 0);
        }
        cooldown = 0;
        status = Status.RUNNING;
        setChanged();
    }

    public void pause() {
        if (!status.active()) return;
        status = Status.PAUSED;
        setChanged();
    }

    public void reset() {
        task = null;
        status = Status.READY;
        cooldown = 0;
        setChanged();
    }

    public void serverTick() {
        if (task == null || !status.active() || !(level instanceof ServerLevel server)) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        int before = task.cursor();
        Status old = status;
        status = switch (task.tick(new BuildPass(server, worldPosition, main, edge))) {
            case RUNNING -> Status.RUNNING;
            case NEED_MAIN -> Status.NEED_MAIN;
            case NEED_EDGE -> Status.NEED_EDGE;
            case CHUNK -> Status.CHUNK;
            case ENTITY -> Status.ENTITY;
            case OUTSIDE -> Status.OUTSIDE;
            case DENIED -> Status.DENIED;
            case DONE -> Status.DONE;
            default -> throw new IllegalStateException("Unexpected cell result");
        };
        if (status.active() && status != Status.RUNNING) cooldown = 9;
        if (before != task.cursor() || old != status) setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.simpleplatformbuilder.platform_builder");
    }

    @Override
    public PlatformBuilderMenu createMenu(int id, Inventory inventory, Player player) {
        return new PlatformBuilderMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("SizeX", sizeX);
        tag.putIntArray("RepeatXYZ", new int[]{plan.repeatX(), plan.repeatZ(), plan.repeatY()});
        tag.putInt("SizeZ", sizeZ);
        tag.putString("Main", String.valueOf(ForgeRegistries.ITEMS.getKey(main)));
        tag.putString("Edge", String.valueOf(ForgeRegistries.ITEMS.getKey(edge)));
        if (task != null) {
            tag.putBoolean("CenteredBelow", true);
            tag.putInt("Cursor", task.cursor());
            tag.putInt("Placed", task.placed());
            tag.putBoolean("Active", status.active());
        }
    }

    private static Item readItem(String name) {
        ResourceLocation key = ResourceLocation.tryParse(name);
        Item item = key == null ? null : ForgeRegistries.ITEMS.getValue(key);
        return item != null && AdjacentMaterials.supported(item) ? item : Items.AIR;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int[] values = tag.getIntArray("RepeatXYZ");
        plan = values.length >= RepeatPlan.FIELDS
                ? new RepeatPlan(values[0], values[1], values[2])
                : RepeatPlan.SINGLE;
        sizeX = tag.contains("SizeX") ? Mth.clamp(tag.getInt("SizeX"), 1, PlatformBuildTask.MAX_SIZE) : 11;
        sizeZ = tag.contains("SizeZ") ? Mth.clamp(tag.getInt("SizeZ"), 1, PlatformBuildTask.MAX_SIZE) : 11;
        main = readItem(tag.getString("Main"));
        edge = readItem(tag.getString("Edge"));
        task = null;
        status = Status.READY;
        cooldown = 0;
        // A forward build from an older save must not resume in a different footprint.
        // A partially completed legacy layout cannot resume at a different pitch.
        if (values.length == 6 && ((values[0] > 1 && values[3] != 0)
                || (values[1] > 1 && values[4] != 0) || (values[2] > 1 && values[5] != 0))) return;
        if (!tag.getBoolean("CenteredBelow")) return;
        if (!tag.contains("Cursor") || main == Items.AIR) return;
        if (edge == Items.AIR && !"minecraft:air".equals(tag.getString("Edge"))) return;
        int cursor = Mth.clamp(tag.getInt("Cursor"), 0, sizeX * sizeZ * plan.count());
        task = new PlatformBuildTask(sizeX, sizeZ, plan, cursor, Mth.clamp(tag.getInt("Placed"), 0, cursor));
        status = cursor == sizeX * sizeZ * plan.count() ? Status.DONE : tag.getBoolean("Active") ? Status.RUNNING : Status.PAUSED;
    }
}
