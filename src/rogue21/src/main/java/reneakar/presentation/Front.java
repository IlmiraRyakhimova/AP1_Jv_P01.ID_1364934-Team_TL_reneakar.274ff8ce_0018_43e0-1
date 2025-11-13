package reneakar.presentation;

import java.io.IOException;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import reneakar.presentation.screens.DeathScreen;
import reneakar.presentation.screens.GameScreen;
import reneakar.presentation.screens.InventeryScreen;
import reneakar.presentation.screens.StartScreen;
import reneakar.presentation.screens.MainScreen;

public class Front {
    public enum ScreenType {
        START, MAIN, INVENTORY, DEATH
    }

    private Terminal terminal;
    private Screen screen;
    private TextGraphics tg;

    private StartScreen startScreen;
    private MainScreen mainScreen;
    private InventeryScreen inventeryScreen;
    private DeathScreen deathScreen;
    private GameScreen currentScreen;


    public void startFront() {
        try {
            terminal = new DefaultTerminalFactory().createTerminal();
            screen = new TerminalScreen(terminal);
            screen.startScreen();
            tg = screen.newTextGraphics();
            initScreens();
            
            currentScreen = deathScreen;
            currentScreen.render();
            
            try {
                Thread.sleep(10000);
            } catch (Exception e) {
                
            }
            
            screen.stopScreen();
        } catch (IOException e){
            System.out.println(e);
        }
    }
    
    private void initScreens() {
        startScreen = new StartScreen(screen, tg);
        mainScreen = new MainScreen(screen, tg);
        inventeryScreen = new InventeryScreen(screen, tg);
        deathScreen = new DeathScreen(screen, tg);
    }
    
    public void showScreen(ScreenType screenType) {
        switch (screenType) {
            case START:
                currentScreen = startScreen;
                break;
            case MAIN:
                currentScreen = mainScreen;
                break;
            case INVENTORY:
                currentScreen = inventeryScreen;
            case DEATH:
                currentScreen = deathScreen;
        }
        currentScreen.render();
    }
}
