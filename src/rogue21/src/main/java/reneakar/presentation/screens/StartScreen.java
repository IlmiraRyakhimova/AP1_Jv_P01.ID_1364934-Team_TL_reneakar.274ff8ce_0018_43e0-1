package reneakar.presentation.screens;

import java.io.IOException;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

public class StartScreen extends GameScreen {
    
    public StartScreen(Screen screen, TextGraphics tg) {
        super(screen, tg);
    }

    @Override
    public void render() {
        clearScreen();
        drawBorder(COLOR_ORANGE);
        printText(1, HEIGHT - 2, COLOR_LIGHT_GRAY, COLOR_BLACK, "имя разбойника?");
        printTextCentered(2, COLOR_BLACK, COLOR_GREY, "Rogue21: Какая-то шляпа, а не игра");
        printTextCentered(4, COLOR_PURPLE, COLOR_BLACK, "Кого винить в этой трагедии:");
        printTextCentered(6, COLOR_WHITE, COLOR_BLACK, "reneakar");
        printTextCentered(7, COLOR_LIGHT_GRAY, COLOR_BLACK, "и");
        printTextCentered(8, COLOR_WHITE, COLOR_BLACK, "boilbrit");
        printTextCentered(9, COLOR_LIGHT_GRAY, COLOR_BLACK, "и");
        printTextCentered(10, COLOR_WHITE, COLOR_BLACK, "spinnetc");
        printTextCentered(12, COLOR_PURPLE, COLOR_BLACK, "Счастлив что удалил jcurses:");
        printTextCentered(14, COLOR_WHITE, COLOR_BLACK, "tamarilt");
        printTextCentered(16, COLOR_YELLOW, COLOR_BLACK, "(Java) Copyright chatGPT");
        printTextCentered(17, COLOR_WHITE, COLOR_BLACK, "Название команды в разработке");
        printTextCentered(18, COLOR_YELLOW, COLOR_BLACK, "Даже стартовый экран украли");



        try {
            screen.refresh();
        } catch (IOException e) {
            System.out.println(e);
        }
    }
}
