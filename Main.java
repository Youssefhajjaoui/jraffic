import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.*;
import app.TrafficLightSystem;
import app.Vehicle;
import app.Direction;
import app.Route;

public class Main extends JPanel implements ActionListener, KeyListener {
    static final int WINDOW_WIDTH = 1000;
    static final int WINDOW_HEIGHT = 800;
    static final int INTERSECTION_SIZE = 120;
    private static final int ROAD_WIDTH = 80;
    private static final int LANE_WIDTH = 40;

    private javax.swing.Timer gameTimer;
    private TrafficLightSystem trafficLights;
    private List<Vehicle> vehicles;
    private boolean[] keysPressed;
    private long lastSpawnTime = 0;
    private static final long SPAWN_COOLDOWN = 500;

    public Main() {
        this.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        this.setBackground(Color.DARK_GRAY);
        this.setFocusable(true);
        this.addKeyListener(this);

        vehicles = new CopyOnWriteArrayList<>();
        keysPressed = new boolean[256];
        trafficLights = new TrafficLightSystem(WINDOW_WIDTH, WINDOW_HEIGHT, INTERSECTION_SIZE);

        gameTimer = new javax.swing.Timer(16, this);
        gameTimer.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawRoads(g2d);
        drawIntersection(g2d);
        drawTrafficLights(g2d);
        drawVehicles(g2d);
        drawUI(g2d);
    }

    private void drawRoads(Graphics2D g) {
        g.setColor(Color.GRAY);

        // Vertical road
        g.fillRect(WINDOW_WIDTH / 2 - ROAD_WIDTH / 2, 0, ROAD_WIDTH, WINDOW_HEIGHT / 2 - INTERSECTION_SIZE / 2);
        g.fillRect(WINDOW_WIDTH / 2 - ROAD_WIDTH / 2, WINDOW_HEIGHT / 2 + INTERSECTION_SIZE / 2, ROAD_WIDTH,
                WINDOW_HEIGHT / 2 - INTERSECTION_SIZE / 2);

        // Horizontal road
        g.fillRect(0, WINDOW_HEIGHT / 2 - ROAD_WIDTH / 2, WINDOW_WIDTH / 2 - INTERSECTION_SIZE / 2, ROAD_WIDTH);
        g.fillRect(WINDOW_WIDTH / 2 + INTERSECTION_SIZE / 2, WINDOW_HEIGHT / 2 - ROAD_WIDTH / 2,
                WINDOW_WIDTH / 2 - INTERSECTION_SIZE / 2, ROAD_WIDTH);

        // Road markings
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[] { 10 }, 0));

        // Vertical road center line
        g.drawLine(WINDOW_WIDTH / 2, 0, WINDOW_WIDTH / 2, WINDOW_HEIGHT / 2 - INTERSECTION_SIZE / 2);
        g.drawLine(WINDOW_WIDTH / 2, WINDOW_HEIGHT / 2 + INTERSECTION_SIZE / 2, WINDOW_WIDTH / 2, WINDOW_HEIGHT);

        // Horizontal road center line
        g.drawLine(0, WINDOW_HEIGHT / 2, WINDOW_WIDTH / 2 - INTERSECTION_SIZE / 2, WINDOW_HEIGHT / 2);
        g.drawLine(WINDOW_WIDTH / 2 + INTERSECTION_SIZE / 2, WINDOW_HEIGHT / 2, WINDOW_WIDTH, WINDOW_HEIGHT / 2);

        g.setStroke(new BasicStroke(1));
    }

    private void drawIntersection(Graphics2D g) {
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(WINDOW_WIDTH / 2 - INTERSECTION_SIZE / 2, WINDOW_HEIGHT / 2 - INTERSECTION_SIZE / 2,
                INTERSECTION_SIZE, INTERSECTION_SIZE);
    }

    private void drawTrafficLights(Graphics2D g) {
        trafficLights.draw(g);
    }

    private void drawVehicles(Graphics2D g) {
        for (Vehicle vehicle : vehicles) {
            vehicle.draw(g);
        }
    }

    private void drawUI(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Controls: Arrow Keys to spawn vehicles, R for random, ESC to exit", 10, 25);
        g.drawString("Vehicles: " + vehicles.size(), 10, 45);
        g.drawString("Traffic Light Status:", 10, 70);
        g.drawString("North-South: " + (trafficLights.isNorthSouthGreen() ? "GREEN" : "RED"), 20, 90);
        g.drawString("East-West: " + (trafficLights.isEastWestGreen() ? "GREEN" : "RED"), 20, 110);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        handleInput();
        updateVehicles();
        trafficLights.update();
        removeOffScreenVehicles();
        repaint();
    }

    private void handleInput() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastSpawnTime < SPAWN_COOLDOWN)
            return;

        if (keysPressed[KeyEvent.VK_UP]) {
            spawnVehicle(Direction.NORTH);
            lastSpawnTime = currentTime;
        } else if (keysPressed[KeyEvent.VK_DOWN]) {
            spawnVehicle(Direction.SOUTH);
            lastSpawnTime = currentTime;
        } else if (keysPressed[KeyEvent.VK_LEFT]) {
            spawnVehicle(Direction.WEST);
            lastSpawnTime = currentTime;
        } else if (keysPressed[KeyEvent.VK_RIGHT]) {
            spawnVehicle(Direction.EAST);
            lastSpawnTime = currentTime;
        } else if (keysPressed[KeyEvent.VK_R]) {
            Direction[] directions = Direction.values();
            spawnVehicle(directions[new Random().nextInt(directions.length)]);
            lastSpawnTime = currentTime;
        } else if (keysPressed[KeyEvent.VK_ESCAPE]) {
            System.exit(0);
        }
    }

    private void spawnVehicle(Direction from) {
        // Check if there's enough space to spawn a new vehicle
        Point spawnPoint = getSpawnPoint(from);
        if (!canSpawnAt(spawnPoint, from))
            return;

        Route route = generateRandomRoute(from);
        Vehicle vehicle = new Vehicle(spawnPoint.x, spawnPoint.y, from, route, WINDOW_WIDTH, WINDOW_HEIGHT, INTERSECTION_SIZE);
        vehicles.add(vehicle);
    }

    private Point getSpawnPoint(Direction from) {
        int centerX = WINDOW_WIDTH / 2;
        int centerY = WINDOW_HEIGHT / 2;
        int laneOffset = LANE_WIDTH / 2;

        switch (from) {
            case NORTH:
                return new Point(centerX - laneOffset, WINDOW_HEIGHT);

            case SOUTH:
                return new Point(centerX + laneOffset, 0);

            case WEST:
                return new Point(WINDOW_WIDTH, centerY - laneOffset);

            case EAST:
                return new Point(0, centerY + laneOffset);

            default:
                return new Point(centerX, centerY);
        }
    }

    private boolean canSpawnAt(Point spawnPoint, Direction from) {
        final int MIN_DISTANCE = 80;
        for (Vehicle v : vehicles) {
            // Check distance to any vehicle, not just those from the same direction
            double distance = spawnPoint.distance(v.getX(), v.getY());
            if (distance < MIN_DISTANCE) {
                return false;
            }
        }
        return true;
    }

    private Route generateRandomRoute(Direction from) {
        Route[] possibleRoutes = { Route.STRAIGHT, Route.LEFT, Route.RIGHT };
        return possibleRoutes[new Random().nextInt(possibleRoutes.length)];
    }

    private void updateVehicles() {
        for (Vehicle vehicle : vehicles) {
            vehicle.update(vehicles, trafficLights);
        }
    }

    private void removeOffScreenVehicles() {
        vehicles.removeIf(vehicle -> vehicle.getX() < -50 || vehicle.getX() > WINDOW_WIDTH + 50 ||
                vehicle.getY() < -50 || vehicle.getY() > WINDOW_HEIGHT + 50);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        keysPressed[e.getKeyCode()] = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        keysPressed[e.getKeyCode()] = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Traffic Intersection Simulation");
        Main game = new Main();

        frame.add(game);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}

// Direction.java
// Route.java
// Vehicle.java
// TrafficLightSystem.java
