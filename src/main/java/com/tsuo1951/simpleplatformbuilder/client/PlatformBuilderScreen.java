package com.tsuo1951.simpleplatformbuilder.client;

import com.tsuo1951.simpleplatformbuilder.blockentity.PlatformBuilderBlockEntity.Status;
import com.tsuo1951.simpleplatformbuilder.builder.PlatformBuildTask;
import com.tsuo1951.simpleplatformbuilder.menu.PlatformBuilderMenu;
import com.tsuo1951.simpleplatformbuilder.menu.PlatformBuilderMenu.Action;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PlatformBuilderScreen extends AbstractContainerScreen<PlatformBuilderMenu> {
    private static final int TEXT = 0xfff1f5f8, MUTED = 0xffb3c5d3, ACCENT = 0xff66e4bd;
    private final List<Button> config = new ArrayList<>();
    private Button run, reset, page, stockPage;
    private boolean counting;
    private boolean repeating;
    private int split;

    public PlatformBuilderScreen(PlatformBuilderMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 256;
        imageHeight = 220;
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("gui.simpleplatformbuilder." + key, args);
    }

    @Override
    protected void init() {
        super.init();
        config.clear();
        dimension(29, Action.X_MINUS_10, Action.X_MINUS, Action.X_PLUS, Action.X_PLUS_10);
        dimension(53, Action.Z_MINUS_10, Action.Z_MINUS, Action.Z_PLUS, Action.Z_PLUS_10);
        selector(80, Action.MAIN_PREV, Action.MAIN_NEXT);
        selector(104, Action.EDGE_PREV, Action.EDGE_NEXT);
        split = config.size();
        pair(80, 46, Action.REPEATX_MINUS, Action.REPEATX_PLUS);
        pair(80, 73, Action.REPEATZ_MINUS, Action.REPEATZ_PLUS);
        page = addRenderableWidget(Button.builder(tr("repeat"), b -> {
            counting = false;
            repeating = !repeating;
            updatePage();
        }).bounds(leftPos + 132, topPos + 2, 58, 19).build());
        stockPage = addRenderableWidget(Button.builder(tr("stock"), b -> {
            repeating = false;
            counting = !counting;
            updatePage();
        }).bounds(leftPos + 192, topPos + 2, 58, 19).build());
        updatePage();
        run = addRenderableWidget(Button.builder(tr("start"),
                b -> send(menu.status().active() ? Action.PAUSE : Action.START))
                .bounds(leftPos + 10, topPos + 190, 144, 20).build());
        reset = addRenderableWidget(Button.builder(tr("reset"), b -> send(Action.RESET))
                .bounds(leftPos + 158, topPos + 190, 88, 20)
                .tooltip(Tooltip.create(tr("reset_hint"))).build());
    }

    private void updatePage() {
        stockPage.setMessage(tr(counting ? "floor_tab" : "stock"));
        page.setMessage(tr(repeating ? "floor_tab" : "repeat"));
        for (int i = 0; i < config.size(); i++) config.get(i).visible = !counting && (i >= split) == repeating;
    }

    private void pair(int x, int y, Action minus, Action plus) {
        button(x, y, 24, "-", minus);
        button(x + 72, y, 24, "+", plus);
    }

    private void send(Action action) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action.ordinal());
        }
    }

    private void button(int x, int y, int width, String label, Action action) {
        config.add(addRenderableWidget(Button.builder(Component.literal(label), b -> send(action))
                .bounds(leftPos + x, topPos + y, width, 20).build()));
    }

    private void dimension(int y, Action minusTen, Action minus, Action plus, Action plusTen) {
        button(53, y, 35, "-10", minusTen);
        button(90, y, 24, "-", minus);
        button(185, y, 24, "+", plus);
        button(211, y, 35, "+10", plusTen);
    }

    private void selector(int y, Action prev, Action next) {
        button(53, y, 20, "<", prev);
        button(226, y, 20, ">", next);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Status status = menu.status();
        boolean editable = status == Status.READY || status == Status.NO_MATERIAL || status == Status.DONE;
        for (Button button : config) button.active = editable;
        run.setMessage(tr(status.active() ? "pause" : editable ? "start" : "resume"));
        reset.active = !editable || status == Status.DONE;
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        int x = mouseX - leftPos, y = mouseY - topPos;
        if (counting && x >= 10 && x < 246 && y >= 48 && y < 98) {
            boolean border = y >= 73;
            Item item = border ? menu.edge() : menu.countedFloor();
            if (item != Items.AIR && (!border || item != menu.countedFloor()))
                g.renderTooltip(font, new ItemStack(item), mouseX, mouseY);
        }
        if (!counting && !repeating && x >= 75 && x < 224 && ((y >= 80 && y < 100) || (y >= 104 && y < 124))) {
            Item item = y < 100 ? menu.main() : menu.edge();
            if (item != Items.AIR) g.renderTooltip(font, new ItemStack(item), mouseX, mouseY);
            else g.renderTooltip(font, tr(y < 100 ? "main_hint" : "edge_hint"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xff78909f);
        g.fill(x + 1, y + 1, x + 255, y + 219, 0xff18242f);
        g.fill(x + 1, y + 1, x + 255, y + 23, 0xff283c4a);
        if (counting) {
            for (int row : new int[]{48, 73})
                g.fill(x + 9, y + row, x + 247, y + row + 22, 0xff0d171f);
        } else if (repeating) {
            for (int row = 46; row <= 73; row += 27) {
                g.fill(x + 106, y + row, x + 150, y + row + 20, 0xff0d171f);
            }
        } else for (int row : new int[]{29, 53, 80, 104}) {
            int inset = row < 80 ? 116 : 75;
            g.fill(x + inset, y + row, x + (row < 80 ? 183 : 224), y + row + 20, 0xff0d171f);
        }
        int total = menu.total();
        int width = progressWidth(menu.cursor(), total);
        g.fill(x + 10, y + 159, x + 246, y + 164, 0xff0d171f);
        g.fill(x + 10, y + 159, x + 10 + width, y + 164, ACCENT);
    }

    private static int progressWidth(int cursor, int total) {
        return (int) Math.min(236L, 236L * cursor / Math.max(1, total));
    }

    private void number(GuiGraphics g, String value, int right, int y, int color) {
        g.drawString(font, value, right - font.width(value), y, color);
    }

    private void stockRow(GuiGraphics g, boolean border, int y, String label) {
        Item item = border ? menu.edge() : menu.countedFloor();
        if (item != Items.AIR) g.renderItem(new ItemStack(item), 11, y);
        g.drawString(font, tr(label), 29, y + 4, TEXT);
        int required = menu.required(border);
        int available = menu.stock(border);
        int missing = Math.max(0, required - available);
        number(g, Integer.toString(required), 115, y + 4, TEXT);
        number(g, Integer.toString(available), 180, y + 4, TEXT);
        number(g, Integer.toString(missing), 243, y + 4, missing > 0 ? 0xffffad77 : ACCENT);
    }

    private void material(GuiGraphics g, int y, Item item, String fallback) {
        if (item == Items.AIR) {
            g.drawCenteredString(font, tr(fallback), 149, y + 6, MUTED);
        } else {
            ItemStack stack = new ItemStack(item);
            g.renderItem(stack, 78, y + 2);
            g.drawString(font, font.substrByWidth(stack.getHoverName(), 122).getString(), 98, y + 6, TEXT);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int x = menu.sizeX(), z = menu.sizeZ(), total = menu.total();
        int edges = menu.edge() == Items.AIR ? 0 : PlatformBuildTask.edgeCount(x, z) * menu.copies();
        g.drawString(font, x + " × 1 × " + z + " | " + menu.copies() + "x", 10, 8, ACCENT);
        if (counting) {
            g.drawString(font, tr("material"), 12, 33, MUTED);
            number(g, tr("left").getString(), 115, 33, MUTED);
            number(g, tr("stock").getString(), 180, 33, MUTED);
            number(g, tr("missing").getString(), 243, 33, MUTED);
            boolean shared = menu.edge() != Items.AIR && menu.edge() == menu.countedFloor();
            stockRow(g, false, 51, shared ? "both" : "main");
            if (!shared && menu.edge() != Items.AIR) stockRow(g, true, 76, "edge");
            else g.drawCenteredString(font, tr(shared ? "combined" : "off"), 128, 80, MUTED);
            g.drawCenteredString(font, tr("estimate"), 128, 108, MUTED);
        } else if (repeating) {
            g.drawCenteredString(font, tr("count"), 128, 31, TEXT);
            for (int i = 0; i < 2; i++) {
                int row = 52 + 27 * i;
                g.drawString(font, "XZ".substring(i, i + 1), 48, row, ACCENT);
                g.drawCenteredString(font, Integer.toString(menu.setting(i)), 128, row, TEXT);
            }
        } else {
            g.drawString(font, "X", 12, 35, MUTED);
            g.drawString(font, "Z", 12, 59, MUTED);
            g.drawCenteredString(font, Integer.toString(x), 149, 35, TEXT);
            g.drawCenteredString(font, Integer.toString(z), 149, 59, TEXT);
            g.drawString(font, tr("main"), 12, 86, MUTED);
            g.drawString(font, tr("edge"), 12, 110, MUTED);
            material(g, 80, menu.main(), "auto");
            material(g, 104, menu.edge(), "off");
        }
        g.drawString(font, tr("cost", total - edges, edges), 10, 132, MUTED);
        g.drawString(font, tr("placed", menu.placed()), 10, 146, TEXT);
        String progress = menu.cursor() + " / " + total;
        g.drawString(font, progress, 246 - font.width(progress), 146, TEXT);
        Status status = menu.status();
        int color = status == Status.RUNNING || status == Status.DONE ? ACCENT : 0xffffd181;
        g.drawCenteredString(font, tr("status." + status.name().toLowerCase(Locale.ROOT)), 128, 172, color);
    }
}
