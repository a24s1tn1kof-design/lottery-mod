package com.example.lottery;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;

public class LotteryScreen extends Screen {
    private static final Identifier CHEST_TEX =
        Identifier.of("minecraft", "textures/gui/container/generic_54.png");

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
        // Фон
        this.renderBackground(ctx, mx, my, delta);

        // Рисуем сундук 9x5 как на скрине
        int guiW = 176, guiH = 114;
        int guiX = (width - guiW) / 2;
        int guiY = (height - guiH) / 2;
        ctx.drawTexture(CHEST_TEX, guiX, guiY, 0, 0, guiW, guiH);

        // Заголовок на экране (а не в чат)
        ctx.drawText(textRenderer, "Лотерея", guiX + 8, guiY + 6, 0x404040, false);

        // 5 цветков в верхнем ряду (слоты 3-7)
        for (int i = 0; i < 5; i++) {
            int slotX = guiX + 8 + (i + 3) * 18;
            int slotY = guiY + 18;
            boolean hover = mx >= slotX && mx <= slotX + 16 && my >= slotY && my <= slotY + 16;

            // Иконка цветка (можно заменить на свою текстуру)
            ctx.drawItem(
                net.minecraft.item.Items.DANDELION.getDefaultStack(),
                slotX, slotY
            );

            // Если навёл — рисуем описание внизу (как ты просил)
            if (hover) {
                ctx.drawTooltip(textRenderer, Text.literal(
                    "Ставка: " + STAKES[i] + "$\nКлик — поставить"
                ), mx, my);
            }
        }

        // Книга в центре третьего ряда (слот 5, ряд 3)
        int bookSlotX = guiX + 8 + 4 * 18;
        int bookSlotY = guiY + 18 + 2 * 18;
        boolean bookHover = mx >= bookSlotX && mx <= bookSlotX + 16
                         && my >= bookSlotY && my <= bookSlotY + 16;

        ctx.drawItem(net.minecraft.item.Items.BOOK.getDefaultStack(), bookSlotX, bookSlotY);

        // Описание книги (как на скриншоте)
        if (bookHover) {
            int chance = myBet == 0 ? 0 : Math.min(99, myBet * 100 / (myBet + 10000));
            ctx.drawTooltip(textRenderer, Text.literal(
                "Статус игры\n" +
                "Джекпот: $" + (myBet * 2) + "\n" +
                "Участников: " + participants + "\n" +
                "Билетов куплено: " + tickets + " + " + (myBet / 500) + "\n" +
                "Ваша ставка: " + myBet + "$\n" +
                "Шанс победы: " + chance + "%"
            ), mx, my);
        }

        // Ставка и таймер на экране
        ctx.drawTextWithShadow(textRenderer, "Ваша ставка: " + myBet + "$", 10, 10, 0x00FFFF);
        int min = timeLeft / 60, sec = timeLeft % 60;
        ctx.drawTextWithShadow(textRenderer, String.format("До итогов: %02d:%02d", min, sec), 10, 25, 0xFFFF00);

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
        int guiW = 176, guiH = 114;
        int guiX = (width - guiW) / 2;
        int guiY = (height - guiH) / 2;

        for (int i = 0; i < 5; i++) {
            int slotX = guiX + 8 + (i + 3) * 18;
            int slotY = guiY + 18;
            if (mx >= slotX && mx <= slotX + 16 && my >= slotY && my <= slotY + 16) {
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
