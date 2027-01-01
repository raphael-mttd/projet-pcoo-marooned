package fr.uca.marooned.physics;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Entity;

import java.util.ArrayList;
import java.util.List;

public class CollisionSystem {
    private static final int MAX_PUSHES = 8; // évite une boucle sans fin si la boîte est coincée

    private final List<Rectangle> walls;
    private final float mapWidth;
    private final float mapHeight;

    public CollisionSystem(List<Rectangle> walls, float mapWidth, float mapHeight) {
        this.walls = new ArrayList<>(walls);
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
    }

    /** Retire un obstacle, par exemple une porte qu'on vient d'ouvrir. */
    public void removeWall(Rectangle wall) {
        walls.remove(wall);
    }

    /** Ajoute un obstacle, par exemple le panneau d'une porte ouverte. */
    public void addWall(Rectangle wall) {
        walls.add(wall);
    }

    /** Rectangle occupé par une entité. */
    public static Rectangle boxOf(Entity entity) {
        return new Rectangle(entity.getX(), entity.getY(), entity.getWidth(), entity.getHeight());
    }

    /** Milieu d'une entité. */
    public static Vector2 centerOf(Entity entity) {
        return boxOf(entity).getCenter(new Vector2());
    }

    /** Ressort la boîte des murs et la garde dans la carte. */
    public void resolve(Rectangle box) {
        for (int i = 0; i < MAX_PUSHES; i++) {
            Rectangle wall = findMostOverlapped(box);
            if (wall == null) {
                break;
            }
            pushOut(box, wall);
        }
        box.x = MathUtils.clamp(box.x, 0, mapWidth - box.width);
        box.y = MathUtils.clamp(box.y, 0, mapHeight - box.height);
    }

    /** Le mur que la boîte recouvre le plus, ou null. En commençant par lui, on glisse le long de deux murs
     * collés sans s'accrocher là où ils se rejoignent. */
    private Rectangle findMostOverlapped(Rectangle box) {
        Rectangle most = null;
        float largest = 0;
        for (Rectangle wall : walls) {
            if (box.overlaps(wall)) {
                float width = Math.min(box.x + box.width, wall.x + wall.width) - Math.max(box.x, wall.x);
                float height = Math.min(box.y + box.height, wall.y + wall.height) - Math.max(box.y, wall.y);
                if (most == null || width * height > largest) {
                    most = wall;
                    largest = width * height;
                }
            }
        }
        return most;
    }

    /** Repousse la boîte par le côté le plus proche. */
    private void pushOut(Rectangle box, Rectangle wall) {
        float left = box.x + box.width - wall.x;
        float right = wall.x + wall.width - box.x;
        float down = box.y + box.height - wall.y;
        float up = wall.y + wall.height - box.y;

        if (Math.min(left, right) < Math.min(down, up)) {
            box.x += left < right ? -left : right;
        } else {
            box.y += down < up ? -down : up;
        }
    }
}
