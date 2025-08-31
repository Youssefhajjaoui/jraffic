package app;

import java.awt.*;

public class TrafficLightSystem {
    private boolean northSouthGreen = true;
    private boolean eastWestGreen = false;
    private long lastSwitchTime = System.currentTimeMillis();
    private static final long LIGHT_DURATION = 3000; // 3 seconds

    private final int windowWidth;
    private final int windowHeight;
    private final int intersectionSize;

    public TrafficLightSystem(int windowWidth, int windowHeight, int intersectionSize) {
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
        this.intersectionSize = intersectionSize;
    }

    public void update() {
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - lastSwitchTime;

        if (northSouthGreen && elapsed > LIGHT_DURATION) {
            northSouthGreen = false;
            eastWestGreen = true;
            lastSwitchTime = currentTime;
        } else if (eastWestGreen && elapsed > LIGHT_DURATION) {
            northSouthGreen = true;
            eastWestGreen = false;
            lastSwitchTime = currentTime;
        }
    }

    public void draw(Graphics2D g) {
        int centerX = windowWidth / 2;
        int centerY = windowHeight / 2;
        int lightSize = 15;
        int offset = 70;

        // North light
        drawLight(g, centerX - 20, centerY - offset, northSouthGreen);

        // South light
        drawLight(g, centerX + 20, centerY + offset, northSouthGreen);

        // East light
        drawLight(g, centerX + offset, centerY - 20, eastWestGreen);

        // West light
        drawLight(g, centerX - offset, centerY + 20, eastWestGreen);
    }

    private void drawLight(Graphics2D g, int x, int y, boolean isGreen) {
        g.setColor(Color.BLACK);
        g.fillRect(x - 10, y - 20, 20, 40);

        // Red light
        g.setColor(isGreen ? Color.DARK_GRAY : Color.RED);
        g.fillOval(x - 8, y - 18, 16, 16);

        // Green light
        g.setColor(isGreen ? Color.GREEN : Color.DARK_GRAY);
        g.fillOval(x - 8, y + 2, 16, 16);
    }

    public boolean isNorthSouthGreen() {
        return northSouthGreen;
    }

    public boolean isEastWestGreen() {
        return eastWestGreen;
    }
}