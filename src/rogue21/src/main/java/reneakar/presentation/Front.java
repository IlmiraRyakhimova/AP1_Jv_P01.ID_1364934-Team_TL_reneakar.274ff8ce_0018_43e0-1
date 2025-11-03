package reneakar.presentation;

import java.io.IOException;

import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

public class Front {
    private static final TextColor COLOR_WHITE = new TextColor.RGB(255, 255, 255);
    private static final TextColor COLOR_BLACK = new TextColor.RGB(0, 0, 0);
    private static final TextColor COLOR_GREY = new TextColor.RGB(180, 180, 180);
    private static final TextColor COLOR_PURPLE = new TextColor.RGB(255, 0, 255);
    public static final TextColor COLOR_YELLOW = new TextColor.RGB(255, 255, 0);
    public static final TextColor COLOR_LIGHT_GRAY = new TextColor.RGB(192, 192, 192);
    

    private static final int WIDTH = 80;
    private static final int  HEIGHT = 24;

    static private Terminal terminal;
    static private Screen screen;
    static private TextGraphics tg;


    public void startFront() {
        try {
            terminal = new DefaultTerminalFactory().createTerminal();
            screen = new TerminalScreen(terminal);
            tg = screen.newTextGraphics();
            screen.startScreen();
            tg.setBackgroundColor(COLOR_BLACK);
            tg.fillRectangle(new TerminalPosition(0, 0), new TerminalSize(WIDTH, HEIGHT), ' ');
            screen.refresh();
            startScreen();
            try {
                Thread.sleep(5000);
            } catch (Exception e) {

            }
        } catch (IOException e){
            System.out.println(e);
        }
    }

    static public void startScreen() {
        tg.setForegroundColor(new TextColor.RGB(255, 140, 0));
        tg.putString(0, 0, "┌");
        tg.putString(WIDTH - 1, 0, "┐");
        tg.putString(0, HEIGHT - 1, "└");
        tg.putString(WIDTH - 1, HEIGHT - 1, "┘");
        for (int x = 1; x < WIDTH - 1; x++) {
            tg.putString(x, 0, "─");
            tg.putString(x, HEIGHT - 1, "─");
        }
        for (int y = 1; y < HEIGHT - 1; y++) {
            tg.putString(0, y, "│");
            tg.putString(WIDTH - 1, y, "│");
        }
        for (int x = 1; x < WIDTH - 1; x++) {
            tg.putString(x, HEIGHT - 3, "─");
        }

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

    public static void printPlayfield(char[][] playfield) {
        for (int x = 0; x < WIDTH - 1; x++) {
            for (int y = 0; y < HEIGHT - 1; y++) {
                tg.putString(x,y, String.valueOf(playfield[x][y]));
            }
        }
    }

    public static void printGame() {
        
    }

    public static void printText(int x, int y, TextColor textColor, TextColor bgColor, String text) {
        tg.setForegroundColor(textColor);
        tg.setBackgroundColor(bgColor);
        tg.putString(x, y, text);
    }

    public static void printTextCentered(int y, TextColor textColor, TextColor bgColor, String text) {
        int x = (WIDTH - text.length()) / 2;
        printText(x, y, textColor, bgColor, text);
    }

    public static void printEvent(String event) {
        printText(0,0, COLOR_GREY, COLOR_BLACK, event);
    } 

    public static void printLevel(int level) {
         printText(0, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Level:" + String.valueOf(level));
    }
    public static void printHits(int hits, int hitsBracket) {
        printText(10, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Hits:" + String.valueOf(hits) + "(" + String.valueOf(hitsBracket) + ")");
    }

    public static void printGold (int gold) {
        printText(20, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Hits:" + String.valueOf(gold));
    }

    public static void printArmor (int armor) {
        printText(30, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Hits:" + String.valueOf(armor));
    }

    public static void printArmor (int exp, int secondExp) {
        printText(30, HEIGHT, COLOR_YELLOW, COLOR_BLACK, "Hits:" + String.valueOf(exp) + "/" + String.valueOf(secondExp) );
    }
}
