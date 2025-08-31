package app;

import java.awt.*;
import java.util.List;
import app.Direction;
import app.Route;

public class Vehicle {
    private double x, y;
    private Direction direction;
    private Route route;
    private double speed = 2.0;
    private boolean stopped = false;
    private Color color;
    private static final int VEHICLE_SIZE = 35;
    private static final int SAFETY_DISTANCE = 45;

    private final int windowWidth;
    private final int windowHeight;
    private final int intersectionSize;

    public Vehicle(double x, double y, Direction direction, Route route, int windowWidth, int windowHeight, int intersectionSize) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.route = route;
        this.color = getColorForRoute(route);
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
        this.intersectionSize = intersectionSize;
    }

    private Color getColorForRoute(Route route) {
        switch (route) {
            case STRAIGHT:
                return Color.BLUE;
            case LEFT:
                return Color.RED;
            case RIGHT:
                return Color.YELLOW;
            default:
                return Color.WHITE;
        }
    }

    public void update(List<Vehicle> allVehicles, TrafficLightSystem lights) {
        stopped = false;

        if (shouldStopAtLight(lights)) {
            stopped = true;
            return;
        }

        if (shouldStopForVehicle(allVehicles)) {
            stopped = true;
            return;
        }
        move();
    }

    private boolean shouldStopAtLight(TrafficLightSystem lights) {
        int cx = windowWidth / 2;
        int cy = windowHeight / 2;
        int half = intersectionSize / 2;
        int stopLineOffset = 20; // Stop line positioned inside the intersection

        switch (direction) {
            case NORTH:
                // Vehicles from North (moving South) stop after entering intersection
                return (y + VEHICLE_SIZE / 2 >= cy - half + stopLineOffset) && !lights.isNorthSouthGreen();
            case SOUTH:
                // Vehicles from South (moving North) stop after entering intersection
                return (y - VEHICLE_SIZE / 2 <= cy + half - stopLineOffset) && !lights.isNorthSouthGreen();
            case EAST:
                // Vehicles from East (moving West) stop after entering intersection
                return (x + VEHICLE_SIZE / 2 >= cx - half + stopLineOffset) && !lights.isEastWestGreen();
            case WEST:
                // Vehicles from West (moving East) stop after entering intersection
                return (x - VEHICLE_SIZE / 2 <= cx + half - stopLineOffset) && !lights.isEastWestGreen();
        }
        return false;
    }

    private boolean shouldStopForVehicle(List<Vehicle> allVehicles) {
        for (Vehicle other : allVehicles) {
            if (other == this)
                continue;

            double distance = getDistanceToVehicle(other);
            if (distance < SAFETY_DISTANCE && isVehicleAhead(other)) {
                return true;
            }
        }
        return false;
    }

    private double getDistanceToVehicle(Vehicle other) {
        return Math.sqrt(Math.pow(x - other.x, 2) + Math.pow(y - other.y, 2));
    }

    private boolean isVehicleAhead(Vehicle other) {
        final double LANE_TOLERANCE = 30;

        switch (direction) {
            case NORTH:
                return Math.abs(x - other.x) < LANE_TOLERANCE && other.y < y;
            case SOUTH:
                return Math.abs(x - other.x) < LANE_TOLERANCE && other.y > y;
            case EAST:
                return Math.abs(y - other.y) < LANE_TOLERANCE && other.x > x;
            case WEST:
                return Math.abs(y - other.y) < LANE_TOLERANCE && other.x < x;
        }
        return false;
    }

    private void move() {
        int cx = windowWidth / 2;
        int cy = windowHeight / 2;
        int half = intersectionSize / 2;

        boolean inIntersection = x > cx - half && x < cx + half &&
                y > cy - half && y < cy + half;

        if (inIntersection) {
            if (route == Route.LEFT) {
                turnLeft();
                route = Route.STRAIGHT; // prevent multiple turns
            } else if (route == Route.RIGHT) {
                turnRight();
                route = Route.STRAIGHT;
            }
        }

        // continue forward in current direction
        switch (direction) {
            case NORTH:
                y -= speed;
                break;
            case SOUTH:
                y += speed;
                break;
            case EAST:
                x += speed;
                break;
            case WEST:
                x -= speed;
                break;
        }
    }

    private void turnLeft() {
        switch (direction) {
            case NORTH:
                direction = Direction.EAST;
                break;
            case SOUTH:
                direction = Direction.WEST;
                break;
            case EAST:
                direction = Direction.SOUTH;
                break;
            case WEST:
                direction = Direction.NORTH;
                break;
        }
    }

    private void turnRight() {
        switch (direction) {
            case NORTH:
                direction = Direction.WEST;
                break;
            case SOUTH:
                direction = Direction.EAST;
                break;
            case EAST:
                direction = Direction.NORTH;
                break;
            case WEST:
                direction = Direction.SOUTH;
                break;
        }
    }

    public void draw(Graphics2D g) {
        // Draw vehicle body as a rounded rectangle for better visibility
        g.setColor(color);
        g.fillRoundRect((int) (x - VEHICLE_SIZE / 2), (int) (y - VEHICLE_SIZE / 2),
                VEHICLE_SIZE, VEHICLE_SIZE, 5, 5);

        // Draw border for better visibility
        g.setColor(Color.BLACK);
        g.drawRoundRect((int) (x - VEHICLE_SIZE / 2), (int) (y - VEHICLE_SIZE / 2),
                VEHICLE_SIZE, VEHICLE_SIZE, 5, 5);

        // Draw direction indicator
        g.setColor(Color.WHITE);
        int arrowSize = 10;
        int[] xPoints = new int[3];
        int[] yPoints = new int[3];

        switch (direction) {
            case NORTH:
                xPoints = new int[] { (int) x, (int) x - arrowSize / 2, (int) x + arrowSize / 2 };
                yPoints = new int[] { (int) y - arrowSize / 2, (int) y + arrowSize / 2, (int) y + arrowSize / 2 };
                break;
            case SOUTH:
                xPoints = new int[] { (int) x, (int) x - arrowSize / 2, (int) x + arrowSize / 2 };
                yPoints = new int[] { (int) y + arrowSize / 2, (int) y - arrowSize / 2, (int) y - arrowSize / 2 };
                break;
            case EAST:
                xPoints = new int[] { (int) x + arrowSize / 2, (int) x - arrowSize / 2, (int) x - arrowSize / 2 };
                yPoints = new int[] { (int) y, (int) y - arrowSize / 2, (int) y + arrowSize / 2 };
                break;
            case WEST:
                xPoints = new int[] { (int) x - arrowSize / 2, (int) x + arrowSize / 2, (int) x + arrowSize / 2 };
                yPoints = new int[] { (int) y, (int) y - arrowSize / 2, (int) y + arrowSize / 2 };
                break;
        }
        g.fillPolygon(xPoints, yPoints, 3);
    }

    // Getters
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Direction getDirection() {
        return direction;
    }

    public Route getRoute() {
        return route;
    }
}