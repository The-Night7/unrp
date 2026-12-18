package com.myriam.unrp.client;

import com.myriam.unrp.ability.CovenantLawChoices;
import com.myriam.unrp.ability.CovenantRules;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * "WRITE A LAW", after the UnOrigin Codex: pick one act, then up to three penalties. Penalty slots are
 * cycle buttons: left click for the next choice, right click for the one before.
 */
public final class CovenantLawScreen extends Screen {
    private final double level;
    private final String command;
    private final List<CovenantLawChoices.Action> actions;
    private final List<CovenantLawChoices.Penalty> penalties;
    /** Index into {@link #penalties} for each of the three slots; -1 is "No penalty". */
    private final int[] picks = {0, -1, -1};
    private int action = 0, actionPage = 0, left, top, w, h;
    private boolean submitted;
    private Button confirm;

    public CovenantLawScreen(double level) {
        this(level, "law");
    }
    public CovenantLawScreen(double level, String command) {
        super(Component.literal(switch (command) {
            case "constitution" -> "CONSTITUTION";
            case "retroactive" -> "RETROACTIVE LAW";
            case "forfeit" -> "TOTAL FORFEIT";
            default -> "WRITE A LAW";
        }));
        this.command = command;
        this.level = level;
        actions = CovenantLawChoices.availableActions(command.equals("constitution") ? CovenantRules.GOD : level);
        penalties = command.equals("forfeit")
            ? CovenantLawChoices.PENALTIES.stream()
                  .filter(p -> p.kind() == com.myriam.unrp.ability.CovenantParse.Kind.ABILITY)
                  .toList()
            : CovenantLawChoices.available(command.equals("constitution") ? CovenantRules.GOD : level);
    }

    /** A button that also answers the right mouse button, stepping backwards. */
    private static final class CycleButton extends Button {
        private final java.util.function.IntConsumer step;
        CycleButton(int x, int y, int width, int height, Component label, java.util.function.IntConsumer step) {
            super(x, y, width, height, label, b -> {}, DEFAULT_NARRATION);
            this.step = step;
        }
        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (!active || !visible || (button != 0 && button != 1) || !clicked(mx, my))
                return false;
            playDownSound(Minecraft.getInstance().getSoundManager());
            step.accept(button == 1 ? -1 : 1);
            return true;
        }
    }

    @Override
    protected void init() {
        clearWidgets();
        w = Math.min(480, width - 16);
        h = Math.min(238, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;
        int half = (w - 30) / 2, bw = (half - 4) / 2;
        // Act grid: two columns; a second page when the window is too short for all fifteen.
        int rows = Math.max(2, (h - 45 - 34) / 18);
        int perPage = rows * 2;
        int pages = (actions.size() + perPage - 1) / perPage;
        actionPage = Math.min(actionPage, pages - 1);
        int start = actionPage * perPage;
        for (int j = 0; j < Math.min(perPage, actions.size() - start); j++) {
            int index = start + j;
            addRenderableWidget(Button.builder(label(actions.get(index).label(), index == action), b -> {
                action = index;
                init();
            }).bounds(left + 10 + (j % 2) * (bw + 4), top + 45 + (j / 2) * 18, bw, 17).build());
        }
        if (pages > 1)
            addRenderableWidget(Button.builder(Component.literal((actionPage + 1) + " / " + pages + " >"), b -> {
                actionPage = (actionPage + 1) % pages;
                init();
            }).bounds(left + 10 + half - 56, top + 26, 56, 16).build());
        // Three penalty slots.
        int px = left + 20 + half;
        for (int slot = 0; slot < picks.length; slot++) {
            int s = slot;
            addRenderableWidget(new CycleButton(px, top + 45 + slot * 22, half, 20, penaltyLabel(slot), dir -> {
                cycle(s, dir);
                init();
            }));
        }
        if (command.equals("law")) {
            int x = left + w - 10;
            var special = Button.builder(Component.literal("Specific rules..."),
                                    b -> minecraft.setScreen(new CovenantSpecificScreen(this)))
                              .bounds(x -= 104, top + 7, 104, 16).build();
            special.active = level >= CovenantRules.ELITE;
            addRenderableWidget(special);
            var claim = Button.builder(Component.literal("Claim..."), b -> {
                if (minecraft.player != null) {
                    submitted = true;
                    minecraft.setScreen(null);
                    minecraft.player.connection.sendCommand("unrp covenant claim");
                }
            }).bounds(x -= 64, top + 7, 60, 16).build();
            claim.active = level >= CovenantRules.HIGH;
            addRenderableWidget(claim);
            addRenderableWidget(Button.builder(Component.literal("Laws..."), b -> {
                if (minecraft.player != null) {
                    submitted = true;
                    minecraft.player.connection.sendCommand("unrp covenant laws");
                }
            }).bounds(x - 60, top + 7, 56, 16).build());
        }
        int footer = (w - 28) / 3;
        confirm = Button.builder(Component.literal("Enact (" + CovenantRules.LAW_AURA + " aura)")
                                     .withStyle(ChatFormatting.GOLD), b -> submit())
                      .bounds(left + 10, top + h - 27, footer, 20).build();
        confirm.active = !chosen().isEmpty() && (!holdLaw() || !heldItem().isEmpty());
        addRenderableWidget(confirm);
        addRenderableWidget(Button.builder(Component.literal("Advanced..."), b -> {
            submitted = true;
            minecraft.setScreen(new ChatScreen("/unrp covenant " + command + " "));
        }).bounds(left + 14 + footer, top + h - 27, footer, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                                .bounds(left + 18 + footer * 2, top + h - 27, footer, 20).build());
    }

    private void cycle(int slot, int dir) {
        int n = penalties.size();
        int value = picks[slot];
        for (int tries = 0; tries <= n; tries++) {
            value = Math.floorMod(value + 1 + dir, n + 1) - 1; // -1 .. n-1
            if (value < 0 || !taken(value, slot))
                break;
        }
        picks[slot] = value;
    }

    private boolean taken(int value, int slot) {
        for (int i = 0; i < picks.length; i++)
            if (i != slot && picks[i] == value)
                return true;
        return false;
    }

    private Component penaltyLabel(int slot) {
        int pick = picks[slot];
        return pick < 0 ? Component.literal("No penalty").withStyle(ChatFormatting.GRAY)
                        : Component.literal(penalties.get(pick).label()).withStyle(ChatFormatting.GOLD);
    }

    private List<CovenantLawChoices.Penalty> chosen() {
        List<CovenantLawChoices.Penalty> out = new ArrayList<>();
        for (int pick : picks)
            if (pick >= 0 && pick < penalties.size())
                out.add(penalties.get(pick));
        return out;
    }

    private boolean holdLaw() {
        return actions.get(action).violation() == com.myriam.unrp.ability.CovenantParse.Viol.HOLD;
    }

    private String heldItem() {
        if (minecraft == null || minecraft.player == null || minecraft.player.getMainHandItem().isEmpty())
            return "";
        return minecraft.player.getMainHandItem().getHoverName().getString();
    }

    private String sentence() {
        return CovenantLawChoices.text(actions.get(action), chosen(), holdLaw() ? heldItem() : null);
    }

    private Component label(String text, boolean selected) {
        return Component.literal((selected ? "> " : "") + text)
            .withStyle(selected ? ChatFormatting.GOLD : ChatFormatting.WHITE);
    }

    private void submit() {
        if (minecraft.player == null || chosen().isEmpty())
            return;
        submitted = true;
        minecraft.player.connection.sendCommand("unrp covenant " + command + " " + sentence());
        minecraft.setScreen(null);
    }

    @Override
    public void tick() {
        if (confirm != null)
            confirm.active = !chosen().isEmpty() && (!holdLaw() || !heldItem().isEmpty());
    }

    @Override
    public void onClose() {
        if (!submitted && minecraft.player != null)
            minecraft.player.connection.sendCommand("unrp covenant cancel");
        minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        UiSkin.panel(g, left, top, w, h, UiSkin.GOLD);
        g.drawString(font, title, left + 10, top + 10, UiSkin.HEAD, false);
        int half = (w - 30) / 2, px = left + 20 + half;
        g.drawString(font, "What is forbidden", left + 10, top + 30, UiSkin.SUB, false);
        g.drawString(font, "Penalties", px, top + 30, UiSkin.SUB, false);
        int y = top + 45 + 3 * 22 + 2;
        g.drawWordWrap(font, Component.literal("Left click for the next choice, right click for the one before."),
            px, y, half, UiSkin.SUB);
        y += 22;
        if (holdLaw()) {
            String item = heldItem();
            g.drawWordWrap(font, Component.literal(item.isEmpty() ? "Hold the item to forbid." : "Forbids: " + item),
                px, y, half, item.isEmpty() ? 0xE06C5A : UiSkin.TEXT);
            y += 12;
        }
        if (chosen().isEmpty())
            g.drawWordWrap(font, Component.literal("Every law needs a penalty."), px, y, half, 0xE06C5A);
        else
            g.drawWordWrap(font, Component.literal(sentence()), px, y, half, UiSkin.TEXT);
        super.render(g, mx, my, partial);
    }
}
