package reneakar.presentation.screens;

import java.io.IOException;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

public class InventeryScreen extends GameScreen{
    public InventeryScreen(Screen screen, TextGraphics tg) {
        super(screen, tg);
    }

    public void render() {
        clearScreen();
        printText(0, HEIGHT - 1, COLOR_WHITE, COLOR_BLACK, "Нажмите пробел чтобы продолжить");
        try {
            screen.refresh();
        } catch (IOException e) {
            System.out.println(e);
        }
    }
}
