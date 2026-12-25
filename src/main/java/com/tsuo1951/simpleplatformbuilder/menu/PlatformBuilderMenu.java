package com.tsuo1951.simpleplatformbuilder.menu;

import com.tsuo1951.simpleplatformbuilder.builder.RepeatPlan;
import com.tsuo1951.simpleplatformbuilder.builder.AdjacentMaterials;
import com.tsuo1951.simpleplatformbuilder.builder.PlatformBuildTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import com.tsuo1951.simpleplatformbuilder.blockentity.PlatformBuilderBlockEntity;
import com.tsuo1951.simpleplatformbuilder.blockentity.PlatformBuilderBlockEntity.Status;
import com.tsuo1951.simpleplatformbuilder.registry.ModMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PlatformBuilderMenu extends AbstractContainerMenu {
    public enum Action {
        X_MINUS_10, X_MINUS, X_PLUS, X_PLUS_10,
        Z_MINUS_10, Z_MINUS, Z_PLUS, Z_PLUS_10,
        MAIN_PREV, MAIN_NEXT, EDGE_PREV, EDGE_NEXT,
        START, PAUSE, RESET,
        REPEATX_MINUS,
        REPEATX_PLUS,
        REPEATZ_MINUS,
        REPEATZ_PLUS
    }

    private static final Action[] ACTIONS = Action.values();
    private static final Status[] STATUSES = Status.values();
    private static final int X = 0, Z = 1, STATUS = 2, MAIN = 3, EDGE = 5, CURSOR = 7, PLACED = 9;
    private static final int AUTO = 11 + RepeatPlan.FIELDS, STOCK = AUTO + 2,
            BORDER = STOCK + 2, LEFT = BORDER + 2, RIM = LEFT + 2;
    private final SimpleContainerData data = new SimpleContainerData(RIM + 2);
    private long refreshAt;
    private final PlatformBuilderBlockEntity machine;

    public PlatformBuilderMenu(int id, Inventory inventory) {
        this(id, inventory, null);
    }

    public PlatformBuilderMenu(int id, Inventory inventory, PlatformBuilderBlockEntity machine) {
        super(ModMenus.PLATFORM_BUILDER.get(), id);
        this.machine = machine;
        data.set(X, 11);
        data.set(Z, 11);
        for (int i = 0; i < RepeatPlan.FIELDS; i++) data.set(11 + i, RepeatPlan.SINGLE.value(i));
        sync();
        addDataSlots(data);
    }

    // Vanilla container properties travel as signed shorts. 256 * 256 requires 17 bits.
    private void putInt(int index, int value) {
        data.set(index, value & 0xffff);
        data.set(index + 1, value >>> 16);
    }

    private int getInt(int index) {
        return data.get(index) & 0xffff | data.get(index + 1) << 16;
    }

    private void sync() {
        if (machine == null) return;
        for (int i = 0; i < RepeatPlan.FIELDS; i++) data.set(11 + i, machine.plan().value(i));
        data.set(X, machine.sizeX());
        data.set(Z, machine.sizeZ());
        data.set(STATUS, machine.status().ordinal());
        putInt(MAIN, Item.getId(machine.main()));
        putInt(EDGE, Item.getId(machine.edge()));
        putInt(CURSOR, machine.cursor());
        putInt(PLACED, machine.placed());
        if (!(machine.getLevel() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (now < refreshAt && status() == lastStatus) return;
        lastStatus = status();
        refreshAt = now + 10;
        var stock = new AdjacentMaterials(level, machine.getBlockPos()).stock(main(), edge());
        boolean separate = edge() != Items.AIR && edge() != stock.floor();
        int rim = separate ? PlatformBuildTask.edgeCount(sizeX(), sizeZ()) * copies()
                - PlatformBuildTask.visitedEdges(sizeX(), sizeZ(), cursor()) : 0;
        putInt(AUTO, Item.getId(stock.floor()));
        putInt(STOCK, stock.floorCount());
        putInt(BORDER, stock.borderCount());
        putInt(LEFT, total() - cursor() - rim);
        putInt(RIM, rim);
    }

    private Status lastStatus;

    public Item countedFloor() { return Item.byId(getInt(AUTO)); }
    public int stock(boolean border) { return getInt(border ? BORDER : STOCK); }
    public int required(boolean border) { return getInt(border ? RIM : LEFT); }

    public int setting(int field) { return data.get(11 + field); }
    public int copies() { return setting(0) * setting(1); }
    public int total() { return sizeX() * sizeZ() * copies(); }
    public int sizeX() { return data.get(X); }
    public int sizeZ() { return data.get(Z); }
    public Status status() { return STATUSES[data.get(STATUS)]; }
    public Item main() { return Item.byId(getInt(MAIN)); }
    public Item edge() { return Item.byId(getInt(EDGE)); }
    public int cursor() { return getInt(CURSOR); }
    public int placed() { return getInt(PLACED); }

    @Override
    public void broadcastChanges() {
        sync();
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return machine == null || (!machine.isRemoved() && player.level() == machine.getLevel()
                && player.distanceToSqr(Vec3.atCenterOf(machine.getBlockPos())) <= 64
                && player.level().getBlockEntity(machine.getBlockPos()) == machine);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (machine == null || !stillValid(player) || player.isSpectator() || !player.mayBuild()
                || id < 0 || id >= ACTIONS.length) return false;
        switch (ACTIONS[id]) {
            case X_MINUS_10 -> machine.resize(-10, 0);
            case X_MINUS -> machine.resize(-1, 0);
            case X_PLUS -> machine.resize(1, 0);
            case X_PLUS_10 -> machine.resize(10, 0);
            case Z_MINUS_10 -> machine.resize(0, -10);
            case Z_MINUS -> machine.resize(0, -1);
            case Z_PLUS -> machine.resize(0, 1);
            case Z_PLUS_10 -> machine.resize(0, 10);
            case MAIN_PREV -> machine.cycle(false, -1);
            case MAIN_NEXT -> machine.cycle(false, 1);
            case EDGE_PREV -> machine.cycle(true, -1);
            case EDGE_NEXT -> machine.cycle(true, 1);
            case START -> machine.start();
            case PAUSE -> machine.pause();
            case RESET -> machine.reset();
            case REPEATX_MINUS -> machine.adjustRepeat(0, -1);
            case REPEATX_PLUS -> machine.adjustRepeat(0, 1);
            case REPEATZ_MINUS -> machine.adjustRepeat(1, -1);
            case REPEATZ_PLUS -> machine.adjustRepeat(1, 1);
        }
        refreshAt = 0;
        broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
