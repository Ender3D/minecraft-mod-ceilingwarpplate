package com.ndrsbox.ceilingwarpplateblock;

import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import com.ndrsbox.ceilingwarpplateblock.network.PlatePayloads;
import java.util.List;
//import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//import net.minecraft.client.gui.GuiGraphics;
//import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.StringWidget;
import net.neoforged.neoforge.network.PacketDistributor;


public class CeilingPlateConfigScreen extends Screen {

    private static final List<Direction> HORIZONTAL_DIRS = List.of(
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    );

    private final BlockPos pos;
    private int offsetX;
    private int offsetY;
    private int offsetZ;
    private Direction facing;
    private boolean preserveMomentum;

    public CeilingPlateConfigScreen(BlockPos pos, PlateConfig initial) {
        super(Component.literal("Ceiling Warp Plate Settings"));
        this.pos = pos;
        this.offsetX = initial.offsetX();
        this.offsetY = initial.offsetY();
        this.offsetZ = initial.offsetZ();
        this.facing = initial.facing();
        this.preserveMomentum = initial.preserveMomentum();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 75;

        this.addRenderableOnly(new StringWidget(centerX - 100, startY - 23, 200, 12, this.title, this.font));

        // X Offset (-8 to +8)
        addOffsetRow(centerX, startY, "X Offset", () -> offsetX, val -> offsetX = val);
        // Y Offset (-8 to +8)
        addOffsetRow(centerX, startY + 26, "Y Offset", () -> offsetY, val -> offsetY = val);
        // Z Offset (-8 to +8)
        addOffsetRow(centerX, startY + 52, "Z Offset", () -> offsetZ, val -> offsetZ = val);

        // Arrival Facing Direction (1.21.1 CycleButton syntax)
        this.addRenderableWidget(CycleButton.<Direction>builder(dir -> Component.literal(dir.getName().toUpperCase()))
                .withValues(HORIZONTAL_DIRS)
                .withInitialValue(facing)
                .create(centerX - 100, startY + 82, 200, 20, Component.literal("Arrival Facing"), (btn, val) -> facing = val));


        // Preserve Momentum Toggle
        this.addRenderableWidget(CycleButton.onOffBuilder(preserveMomentum)
                .create(centerX - 100, startY + 108, 200, 20, Component.literal("Preserve Momentum"), (btn, val) -> preserveMomentum = val));

        // Save & Cancel Buttons
        this.addRenderableWidget(Button.builder(Component.literal("Save"), btn -> {
            PlateConfig updated = new PlateConfig(offsetX, offsetY, offsetZ, facing, preserveMomentum).clamp();
            PacketDistributor.sendToServer(new PlatePayloads.SavePlateConfigPayload(pos, updated));
            this.onClose();
        }).bounds(centerX - 100, startY + 140, 95, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, btn -> this.onClose())
                .bounds(centerX + 5, startY + 140, 95, 20).build());
    }

    private void addOffsetRow(int centerX, int y, String label, java.util.function.IntSupplier getter, java.util.function.IntConsumer setter) {
        Button valueBtn = Button.builder(Component.literal(label + ": " + formatOffset(getter.getAsInt())), btn -> {})
                .bounds(centerX - 68, y, 136, 20)
                .build();
        valueBtn.active = false;

        this.addRenderableWidget(Button.builder(Component.literal("-"), btn -> {
            setter.accept(Math.max(-8, getter.getAsInt() - 1));
            valueBtn.setMessage(Component.literal(label + ": " + formatOffset(getter.getAsInt())));
        }).bounds(centerX - 100, y, 28, 20).build());

        this.addRenderableWidget(valueBtn);

        this.addRenderableWidget(Button.builder(Component.literal("+"), btn -> {
            setter.accept(Math.min(8, getter.getAsInt() + 1));
            valueBtn.setMessage(Component.literal(label + ": " + formatOffset(getter.getAsInt())));
        }).bounds(centerX + 72, y, 28, 20).build());
    }

    private static String formatOffset(int val) {
        return val > 0 ? "+" + val : String.valueOf(val);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 98, 0xFFFFFF);
    }

}
