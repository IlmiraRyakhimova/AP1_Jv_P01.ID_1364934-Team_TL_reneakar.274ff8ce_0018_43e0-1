package reneakar.presentation.screens;

import java.io.IOException;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

public class DeathScreen extends GameScreen {
    public DeathScreen(Screen screen, TextGraphics tg) {
        super(screen, tg);
    }

    @Override
    public void render() {
        clearScreen();
        printTextCentered(5, COLOR_ORANGE, COLOR_BLACK, "┌───────────────────────────┐");
        printTextCentered(6, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(7, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(8, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(9, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(10, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(11, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(12, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(13, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(14, COLOR_ORANGE, COLOR_BLACK, "|                           |");
        printTextCentered(15, COLOR_ORANGE,COLOR_BLACK, "|                           |");
        printTextCentered(16, COLOR_ORANGE,COLOR_BLACK, "|                           |");
        printTextCentered(17, COLOR_ORANGE,COLOR_BLACK, "|                           |");
        printTextCentered(18, COLOR_ORANGE,COLOR_BLACK, "|                           |");
        printTextCentered(19, COLOR_ORANGE,COLOR_BLACK, "|                           |");
        printTextCentered(19, COLOR_RED,COLOR_BLACK, "*      *      *");
        printTextCentered(20, COLOR_ORANGE,COLOR_BLACK, "|                           |");
        printTextCentered(21, COLOR_GREEN, COLOR_BLACK, "___\\/(\\/)/(\\/ \\\\(//)\\)\\/(//)\\\\)//(\\__");
        printTextCentered(8, COLOR_WHITE, COLOR_BLACK, "Покойся");
        printTextCentered(9, COLOR_WHITE, COLOR_BLACK, "c");
        printTextCentered(10, COLOR_WHITE, COLOR_BLACK, "миром");
        printTextCentered(13, COLOR_WHITE, COLOR_BLACK, "никнейм");
        printTextCentered(14, COLOR_WHITE, COLOR_BLACK, "умер от");
        printTextCentered(15, COLOR_WHITE, COLOR_BLACK, "монстр");
        printText(0, HEIGHT - 1, COLOR_GREY, COLOR_BLACK, "Нажмите пробел чтобы что-то");


        try {
            screen.refresh();
        } catch (IOException e) {
            System.out.println(e);
        }
    }
    
}
