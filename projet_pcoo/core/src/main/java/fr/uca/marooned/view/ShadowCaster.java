package fr.uca.marooned.view;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

/** Calcule ce que les murs cachent à celui qui regarde.
 * Un mur a deux parties : sa face, tournée vers la caméra, qu'on voit quand on est en dessous, et son dessus, toujours
 * dans l'ombre. L'ombre part donc du côté du mur le plus proche. Des murs collés forment un seul bloc. */
public class ShadowCaster {
    private static final float FACE_HEIGHT = 46; // hauteur de la face dans grotte_murs.png
    private static final float STRETCH = 50; // l'ombre s'étire bien au-delà de l'écran
    private static final float OUTSIDE = 0.5f; // pour regarder juste à côté d'un mur, en pixels
    private static final float INSIDE = 1; // les coins d'une zone sont testés un peu à l'intérieur

    /** Un morceau du contour : ses deux bouts, et la direction qui sort du mur. */
    private record Edge(Vector2 start, Vector2 end, Vector2 outward) {
    }

    private final List<Rectangle> faces = new ArrayList<>();
    private final List<Rectangle> tops = new ArrayList<>();
    private final List<Edge> outline = new ArrayList<>();

    public ShadowCaster(List<Rectangle> walls) {
        for (Rectangle wall : walls) {
            split(wall, walls);
        }
        addOutline(tops, tops); // les dessus font de l'ombre même sur les faces
        addOutline(faces, walls);
    }

    /** Les faces des murs. Au moteur de rendu de les assombrir selon la place d'Edward. */
    public List<Rectangle> getFaces() {
        return faces;
    }

    /** Les zones cachées, en quadrilatères (x, y, x, y...) : le dessus des murs, et tout ce qui est derrière eux. */
    public List<float[]> shadowsFrom(Vector2 eye) {
        List<float[]> shadows = new ArrayList<>();
        for (Rectangle top : tops) {
            float right = top.x + top.width;
            float up = top.y + top.height;
            shadows.add(new float[] {top.x, top.y, right, top.y, right, up, top.x, up});
        }
        for (Edge edge : outline) {
            if (new Vector2(eye).sub(edge.start()).dot(edge.outward()) < 0) {
                shadows.add(stretch(edge.start(), edge.end(), eye));
            }
        }
        return shadows;
    }

    /** Vrai si ces ombres couvrent toute la zone : on regarde ses quatre coins et son milieu. */
    public static boolean covers(List<float[]> shadows, Rectangle zone) {
        float right = zone.x + zone.width - INSIDE;
        float up = zone.y + zone.height - INSIDE;
        return isInShadow(shadows, zone.x + INSIDE, zone.y + INSIDE) && isInShadow(shadows, right, zone.y + INSIDE)
            && isInShadow(shadows, zone.x + INSIDE, up) && isInShadow(shadows, right, up)
            && isInShadow(shadows, zone.x + zone.width / 2, zone.y + zone.height / 2);
    }

    private static boolean isInShadow(List<float[]> shadows, float x, float y) {
        return shadows.stream().anyMatch(shadow -> Intersector.isPointInPolygon(shadow, 0, shadow.length, x, y));
    }

    /** Sépare un mur en faces et en dessus. Il n'y a une face que là où rien n'est collé sous le mur. */
    private void split(Rectangle wall, List<Rectangle> walls) {
        float height = Math.min(FACE_HEIGHT, wall.height);
        float right = wall.x + wall.width;
        float end = wall.x; // où s'arrête la face précédente
        for (float[] part : freeParts(walls, wall.y - OUTSIDE, wall.x, right, false)) {
            faces.add(new Rectangle(part[0], wall.y, part[1] - part[0], height));
            addTop(end, wall.y, part[0], wall.y + height);
            end = part[1];
        }
        addTop(end, wall.y, right, wall.y + height);
        addTop(wall.x, wall.y + height, right, wall.y + wall.height);
    }

    private void addTop(float left, float bottom, float right, float up) {
        if (right > left && up > bottom) {
            tops.add(new Rectangle(left, bottom, right - left, up - bottom));
        }
    }

    /** Ajoute au contour les côtés de ces blocs qui ne touchent aucun des voisins. */
    private void addOutline(List<Rectangle> blocks, List<Rectangle> neighbours) {
        for (Rectangle block : blocks) {
            float right = block.x + block.width;
            float up = block.y + block.height;
            for (float[] part : freeParts(neighbours, block.x - OUTSIDE, block.y, up, true)) {
                outline.add(new Edge(new Vector2(block.x, part[0]), new Vector2(block.x, part[1]), new Vector2(-1, 0)));
            }
            for (float[] part : freeParts(neighbours, right + OUTSIDE, block.y, up, true)) {
                outline.add(new Edge(new Vector2(right, part[0]), new Vector2(right, part[1]), new Vector2(1, 0)));
            }
            for (float[] part : freeParts(neighbours, block.y - OUTSIDE, block.x, right, false)) {
                outline.add(new Edge(new Vector2(part[0], block.y), new Vector2(part[1], block.y), new Vector2(0, -1)));
            }
            for (float[] part : freeParts(neighbours, up + OUTSIDE, block.x, right, false)) {
                outline.add(new Edge(new Vector2(part[0], up), new Vector2(part[1], up), new Vector2(0, 1)));
            }
        }
    }

    /** Les parties d'un côté, de from à to, qui ne sont pas collées à un autre mur.
     * line est la position d'une ligne juste à côté : un x si le côté est vertical, sinon un y. */
    private static List<float[]> freeParts(List<Rectangle> walls, float line, float from, float to, boolean vertical) {
        List<float[]> parts = new ArrayList<>();
        parts.add(new float[] {from, to});
        for (Rectangle other : walls) {
            float near = vertical ? other.x : other.y;
            float thickness = vertical ? other.width : other.height;
            if (line > near && line < near + thickness) {
                float start = vertical ? other.y : other.x;
                parts = cut(parts, start, start + (vertical ? other.height : other.width));
            }
        }
        return parts;
    }

    /** Enlève de ces parties tout ce qui est entre start et end. */
    private static List<float[]> cut(List<float[]> parts, float start, float end) {
        List<float[]> left = new ArrayList<>();
        for (float[] part : parts) {
            if (part[0] < Math.min(part[1], start)) {
                left.add(new float[] {part[0], Math.min(part[1], start)});
            }
            if (part[1] > Math.max(part[0], end)) {
                left.add(new float[] {Math.max(part[0], end), part[1]});
            }
        }
        return left;
    }

    /** Étire un morceau du contour, en s'éloignant de l'œil. */
    private static float[] stretch(Vector2 start, Vector2 end, Vector2 eye) {
        return new float[] {
            start.x, start.y,
            end.x, end.y,
            end.x + (end.x - eye.x) * STRETCH, end.y + (end.y - eye.y) * STRETCH,
            start.x + (start.x - eye.x) * STRETCH, start.y + (start.y - eye.y) * STRETCH
        };
    }
}
