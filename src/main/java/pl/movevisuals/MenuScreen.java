package pl.movevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private int row;

    public MenuScreen() {
        super(Text.literal("Move Visuals"));
    }

    @Override
    protected void init() {
        row = 0;
        Config c = MoveVisuals.config;
        toggle("Czapka Mikołaja", () -> c.santaHat, () -> c.santaHat = !c.santaHat);
        toggle("China Hat", () -> c.chinaHat, () -> c.chinaHat = !c.chinaHat);
        toggle("Aureola", () -> c.halo, () -> c.halo = !c.halo);
        toggle("Skrzydła", () -> c.wings, () -> c.wings = !c.wings);
        toggle("Kółka przy skoku", () -> c.jumpCircles, () -> c.jumpCircles = !c.jumpCircles);
        toggle("Hologram po zabiciu", () -> c.killHologram, () -> c.killHologram = !c.killHologram);
        toggle("Hologram też dla mobów", () -> c.mobHologram, () -> c.mobHologram = !c.mobHologram);
        addDrawableChild(ButtonWidget.builder(Text.literal("§eTest: postaw NPC"), button -> {
            TestNpc.spawn(client);
            close();
        }).dimensions(width / 2 - 100, 45 + row++ * 24, 200, 20).build());
    }

    private void toggle(String name, BooleanSupplier value, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, value.getAsBoolean()), button -> {
            flip.run();
            button.setMessage(label(name, value.getAsBoolean()));
            MoveVisuals.config.save();
        }).dimensions(width / 2 - 100, 45 + row++ * 24, 200, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "§aWŁ" : "§cWYŁ"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "§a§lMove §f§lVisuals", width / 2, 25, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
