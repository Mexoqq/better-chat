package dev.chatbg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Slider for the chat background. It drives the game's own "Text Background Opacity" option, so it is saved by the game. */
public class ChatBgScreen extends Screen {
    private final Screen parent;
    public ChatBgScreen(Screen parent) { super(Component.literal("Chat background")); this.parent = parent; }

    public static void apply(double v, boolean save) {
        Minecraft mc = Minecraft.getInstance();
        mc.options.textBackgroundOpacity().set(Math.max(0.0, Math.min(1.0, v)));
        if (save) mc.options.save();
    }

    private static class OpacitySlider extends AbstractSliderButton {
        OpacitySlider(int x, int y, int w, int h, double current) { super(x, y, w, h, Component.empty(), current); updateMessage(); }
        @Override protected void updateMessage() { setMessage(Component.literal("Background opacity: " + Math.round(this.value * 100) + "%")); }
        @Override protected void applyValue() { apply(this.value, false); }
    }

    @Override
    protected void init() {
        Minecraft mc = Minecraft.getInstance();
        int cx = this.width / 2, y = this.height / 2 - 50;
        addRenderableWidget(new OpacitySlider(cx - 150, y, 300, 20, mc.options.textBackgroundOpacity().get()));
        boolean everywhere = !mc.options.backgroundForChatOnly().get();
        addRenderableWidget(Button.builder(Component.literal("Also change other text backgrounds (subtitles...): " + (everywhere ? "ON" : "OFF")), b -> {
            boolean now = mc.options.backgroundForChatOnly().get();
            mc.options.backgroundForChatOnly().set(!now);
            b.setMessage(Component.literal("Also change other text backgrounds (subtitles...): " + (now ? "ON" : "OFF")));
        }).bounds(cx - 150, y + 26, 300, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(cx - 100, y + 120, 200, 20).build());
    }

    @Override
    public void onClose() { Minecraft.getInstance().options.save(); this.minecraft.setScreen(parent); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int cx = this.width / 2, y = this.height / 2 - 50;
        g.drawCenteredString(this.font, this.title, cx, y - 28, 0xFFFFFFFF);
        // live preview of a chat line
        double op = Minecraft.getInstance().options.textBackgroundOpacity().get();
        int a = (int) Math.round(op * 255);
        g.fill(cx - 150, y + 56, cx + 150, y + 100, 0x60808080);
        g.fill(cx - 148, y + 60, cx + 148, y + 70, a << 24);
        g.fill(cx - 148, y + 72, cx + 148, y + 82, a << 24);
        g.fill(cx - 148, y + 84, cx + 148, y + 94, a << 24);
        g.drawString(this.font, "<Player> this is how chat looks", cx - 145, y + 61, 0xFFFFFFFF);
        g.drawString(this.font, "<Friend> 0% = no box, 100% = solid", cx - 145, y + 73, 0xFFFFFFFF);
        g.drawString(this.font, "[Server] preview", cx - 145, y + 85, 0xFFFFFFFF);
    }
}
