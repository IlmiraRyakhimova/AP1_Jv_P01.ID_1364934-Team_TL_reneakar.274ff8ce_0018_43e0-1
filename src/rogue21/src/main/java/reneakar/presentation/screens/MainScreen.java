package reneakar.presentation.screens;

import java.io.IOException;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;


public class MainScreen extends GameScreen {
    public MainScreen(Screen screen, TextGraphics tg) {
        super(screen, tg);
    }

    @Override
    public void render() {
        clearScreen();
        printText(0, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Уровень:");
        printText(10, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Здоровье:");
        printText(20, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Золото:");
        printText(30, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Броня:");
        printText(40, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Опыт:");
         try {
            screen.refresh();
        } catch (IOException e) {
            System.out.println(e);
        }
    }

   public void printEvent(String event) {
        printText(0,0, COLOR_GREY, COLOR_BLACK, event);
    }
}
