package com.example.lottery;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.RenderPipelines;
import net.minecraft.item.Items;

public class LotteryScreen extends Screen {
    private static final Identifier CHEST_TEX =
        Identifier.of("minecraft", "textures/gui/container/generic_54.png");

    private static final int[] STAKES = {500, 1000, 100000, 500000, 1000000};
    private int myBet = 0, timeLeft = 300, participants, tickets;
    private boolean finished = false;
    private int endResult = 0; // 0 - нет, 1 - выигрыш, 2 - проигрыш

    public LotteryScreen() {
        super(Text.literal("Лотерея"));
        participants = 3 + (int)(Math.random() * 10);
        tickets = 10 + (int)(Math.random() * 50);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int guiW = 176, guiH = 114;
        int guiX = (width - guiW) / 2;
        int guiY = (height - guiH) / 2;

        // Фон сундука
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, CHEST_TEX,
                guiX, guiY, 0.0F, 0.0F, guiW, guiH, 256, 256);

        // Заголовок
        ctx.drawText(textRenderer, "Лотерея", guiX + 8, guiY + 6, 0x404040, false);

        // 5 цветков в верхнем ряду (слоты 3-7)
        for (int i = 0; i < 5; i++) {
            int slotX = guiX + 8 + (i + 3) * 18;
            int slotY = guiY + 18;
            boolean hover = mx >= slotX && mx <= slotX + 16 && my >= slotY && my <= slotY + 16;

            ctx.drawItem(Items.DANDELION.getDefaultStack(), slotX, slotY);

            if (hover) {
                ctx.drawTooltip(textRenderer, Text.literal(
                    "Ставка: " + STAKES[i] + "$\nКлик — поставить"
                ), mx, my);
            }
        }

        // Книга в центре третьего ряда
        int bookSlotX = guiX + 8 + 4 * 18;
        int bookSlotY = guiY + 18 + 2 * 18;
        boolean bookHover = mx >= bookSlotX && mx <= bookSlotX + 16
                         && my >= bookSlotY && my <= bookSlotY + 16;

        ctx.drawItem(Items.BOOK.getDefaultStack(), bookSlotX, bookSlotY);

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

        // Текст на экране (не в чат)
        ctx.drawTextWithShadow(textRenderer, "Ваша ставка: " + myBet + "$", 10, 10, 0x00FFFF);
        int min = timeLeft / 60, sec = timeLeft % 60;
        ctx.drawTextWithShadow(textRenderer, String.format("До итогов: %02d:%02d", min, sec), 10, 25, 0xFFFF00);

        // Экран победы/проигрыша поверх всего
        if (endResult == 1) {
            ctx.drawCenteredTextWithShadow(textRenderer,
                "Вы выиграли!", width / 2, height / 2 - 20, 0x00FF00);
            ctx.drawCenteredTextWithShadow(textRenderer,
                "Выигрыш: " + (myBet * 2) + "$", width / 2, height / 2, 0x00FF00);
        } else if (endResult == 2) {
            ctx.drawCenteredTextWithShadow(textRenderer,
                "Вы проиграли!", width / 2, height / 2 - 20, 0xFF0000);
            ctx.drawCenteredTextWithShadow(textRenderer,
                "Минус: " + myBet + "$", width / 2, height / 2, 0xFF0000);
        }

        super.render(ctx, mx, my, delta);
    }

    @Override
    public void tick() {
        if (!finished && timeLeft > 0) timeLeft--;
        if (timeLeft == 0 && !finished) {
            finished = true;
            boolean win = Math.random() < 0.3;
            if (win) {
                endResult = 1;
            } else {
                endResult = 2;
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
