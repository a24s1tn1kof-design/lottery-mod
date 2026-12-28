package com.example.lottery;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class LotteryScreen extends Screen {
    private static final int[] STAKES = {500, 1000, 100000, 500000, 1000000};
    private int myBet = 0, timeLeft = 300, participants, tickets;
    private boolean finished = false;

    public LotteryScreen() {
        super(Text.literal("Лотерея"));
        participants = 3 + (int)(Math.random() * 10);
        tickets = 10 + (int)(Math.random() * 50);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        this.renderBackground(ctx);
        ctx.drawCenteredTextWithShadow(textRenderer, "Лотерея", width / 2, 20, 0xFFFFFF);

        for (int i = 0; i < 5; i++) {
            int x = width / 2 - 100 + i * 40, y = 60;
            boolean hover = mx >= x && mx <= x + 30 && my >= y && my <= y + 30;
            ctx.fill(x, y, x + 30, y + 30, hover ? 0xFFFFAA00 : 0xFF555555);
            ctx.drawCenteredTextWithShadow(textRenderer, "✿", x + 15, y + 10, 0xFFFF00);
        }

        int bx = width / 2 - 15, by = 110;
        ctx.fill(bx, by, bx + 30, by + 30, 0xFF8B4513);
        ctx.drawCenteredTextWithShadow(textRenderer, "📖", bx + 15, by + 10, 0xFFFFFF);

        ctx.drawTextWithShadow(textRenderer, "Ваша ставка: " + myBet + "$", 20, 160, 0x00FFFF);
        int min = timeLeft / 60, sec = timeLeft % 60;
        ctx.drawTextWithShadow(textRenderer, String.format("До итогов: %02d:%02d", min, sec), 20, 180, 0xFFFF00);

        if (mx >= bx && mx <= bx + 30 && my >= by && my <= by + 30) {
            int chance = myBet == 0 ? 0 : Math.min(99, myBet * 100 / (myBet + 10000));
            ctx.drawTooltip(textRenderer, Text.literal(
                "Статус игры\nДжекпот: $" + (myBet * 2) +
                "\nУчастников: " + participants +
                "\nБилетов: " + tickets + " + " + (myBet / 500) +
                "\nВаша ставка: " + myBet + "$" +
                "\nШанс победы: " + chance + "%"
            ), mx, my);
        }
        super.render(ctx, mx, my, delta);
    }

    @Override
    public void tick() {
        if (!finished && timeLeft > 0) timeLeft--;
        if (timeLeft == 0 && !finished) {
            finished = true;
            boolean win = Math.random() < 0.3;
            client.setScreen(null);
            if (win) {
                client.player.sendMessage(Text.literal("Вы выиграли! Выигрыш: " + (myBet * 2)).formatted(net.minecraft.util.Formatting.GREEN), false);
            } else {
                client.player.sendMessage(Text.literal("Вы проиграли! Минус: " + myBet).formatted(net.minecraft.util.Formatting.RED), false);
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int button = click.button();
        for (int i = 0; i < 5; i++) {
            int x = width / 2 - 100 + i * 40, y = 60;
            if (mx >= x && mx <= x + 30 && my >= y && my <= y + 30) {
                if (myBet + STAKES[i] > 2000000) {
                    client.player.sendMessage(Text.literal("Нельзя больше поставить"), false);
                } else {
                    myBet += STAKES[i];
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }
}
