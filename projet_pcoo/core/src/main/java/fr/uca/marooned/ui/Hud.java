package fr.uca.marooned.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.model.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Informations affichées en permanence : la vie, les objets et les pièces du bateau. */
public class Hud implements Disposable {
    private static final float SLOT = 40; // taille d'une case
    private static final float GAP = 6; // espace entre deux cases
    private static final float ICON = 30; // taille de l'objet dans la case
    private static final float LEFT = 10;
    private static final float BAR_WIDTH = 150; // barre de vie
    private static final float BAR_HEIGHT = 18;
    private static final float BAR_LEFT = (640 - BAR_WIDTH) / 2; // centrée
    private static final float BAR_BOTTOM = 480 - 10 - BAR_HEIGHT; // en haut de l'écran (y part du bas)
    private static final float BOTTOM = 480 - 10 - SLOT; // bas des cases, en haut de l'écran
    private static final String SHIP_PART = "ship_part"; // catégorie des pièces dans items.json
    private static final Color MISSING = new Color(0.4f, 0.4f, 0.45f, 0.8f); // assombrit une pièce manquante
    private static final float FOUND_DURATION = 1; // durée de l'effet quand on trouve une pièce, en secondes
    private static final float RING_SIZE = 16; // de combien l'éclat doré s'agrandit, en pixels

    private final SpriteBatch batch = new SpriteBatch(); // dessine les images et le texte
    private final ShapeRenderer shapes = new ShapeRenderer(); // dessine les cadres
    private final BitmapFont font = new BitmapFont(); // police intégrée de LibGDX
    private final Map<String, Float> foundSince = new HashMap<>(); // temps écoulé depuis la découverte de chaque pièce
    private final Map<String, TextureRegion> icons = new HashMap<>(); // images déjà chargées
    private final List<String> shipParts = new ArrayList<>(); // identifiants des pièces à trouver
    // Repère fixe de 640 x 480 : le HUD ne bouge pas avec la caméra
    private final Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, 640, 480);

    /** Retient les pièces du bateau, d'après leur catégorie dans items.json. */
    public Hud(Map<String, ItemDefinition> items) {
        for (ItemDefinition item : items.values()) {
            if (SHIP_PART.equals(item.getCategory())) {
                shipParts.add(item.getId());
            }
        }
    }

    /** Affiche sans effet les pièces déjà possédées, quand la partie reprend à un feu de camp. */
    public void skipFoundEffect(Player player) {
        for (String part : shipParts) {
            if (player.hasItem(part)) {
                foundSince.put(part, FOUND_DURATION);
            }
        }
    }

    /** Appelée à chaque image : la vie au centre, les objets à gauche, les pièces du bateau à droite. */
    public void render(Player player, float delta) {
		drawHealthBar(player);
        drawItems(player);
        drawShipParts(player, delta);
    }

    /** Une case par objet possédé, avec sa quantité. */
    private void drawItems(Player player) {
        // TreeMap : trié par identifiant, donc les cases ne changent pas d'ordre
        Map<String, Integer> inventory = new TreeMap<>(player.getInventorySnapshot());
        inventory.keySet().removeAll(shipParts);
        drawSlots(LEFT, inventory.size());

        batch.setProjectionMatrix(screen);
        batch.begin();
        float x = LEFT;
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            drawIcon(entry.getKey(), x, 1, Color.WHITE);
            // Quantité en bas à droite de la case
            font.draw(batch, "x" + entry.getValue(), x, BOTTOM + 15, SLOT - 3, Align.right, false);
            x += SLOT + GAP; // case suivante
        }
        batch.end();
    }

    /** Une case par pièce à trouver, toujours visible : en sombre tant qu'elle manque. */
    private void drawShipParts(Player player, float delta) {
        float x = 640 - LEFT + GAP - shipParts.size() * (SLOT + GAP); // aligné à droite
        drawSlots(x, shipParts.size());
        for (int i = 0; i < shipParts.size(); i++) {
            String part = shipParts.get(i);
            if (player.hasItem(part)) {
                foundSince.merge(part, Math.min(delta, 1 / 30f), Float::sum);
                drawRing(x + i * (SLOT + GAP), foundProgress(part));
            }
        }

        batch.setProjectionMatrix(screen);
        batch.begin();
        for (String part : shipParts) {
            if (player.hasItem(part)) {
                float left = 1 - foundProgress(part); // de 1 à 0 pendant l'effet
                drawIcon(part, x, 1 + left * left, Color.WHITE); // deux fois plus grande au début
            } else {
                drawIcon(part, x, 1, MISSING);
            }
            x += SLOT + GAP;
        }
        batch.end();
    }

    /** Avancée de l'effet d'une pièce trouvée, de 0 (à l'instant) à 1 (terminé). */
    private float foundProgress(String part) {
        return Math.min(foundSince.get(part) / FOUND_DURATION, 1);
    }

    /** Éclat doré : deux cadres qui s'agrandissent autour de la case, puis disparaissent. */
    private void drawRing(float x, float progress) {
        if (progress >= 1) {
            return;
        }
        shapes.setProjectionMatrix(screen);
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(Color.GOLD);
        shapes.rect(x, BOTTOM, SLOT, SLOT);
        for (float margin : new float[] {progress * RING_SIZE, progress * RING_SIZE / 2}) {
            shapes.rect(x - margin, BOTTOM - margin, SLOT + 2 * margin, SLOT + 2 * margin);
        }
        shapes.end();
    }

    /** Dessine un objet au milieu de la case qui commence en x, avec ce zoom et cette teinte. */
    private void drawIcon(String itemId, float x, float zoom, Color tint) {
        TextureRegion icon = iconOf(itemId);
        if (icon == null) {
            return;
        }
        // Agrandi pour remplir la case, sans déformer, puis centré
        float scale = zoom * ICON / Math.max(icon.getRegionWidth(), icon.getRegionHeight());
        float width = icon.getRegionWidth() * scale;
        float height = icon.getRegionHeight() * scale;
        batch.setColor(tint);
        batch.draw(icon, x + (SLOT - width) / 2, BOTTOM + (SLOT - height) / 2, width, height);
        batch.setColor(Color.WHITE);
    }

	/** Dessine la barre de vie : fond, partie remplie, contour, puis le texte. */
	private void drawHealthBar(Player player) {
	    float ratio = (float) player.getHp() / player.getMaxHp(); // entre 0 et 1
	
	    shapes.setProjectionMatrix(screen);
	    shapes.begin(ShapeRenderer.ShapeType.Filled);
	    shapes.setColor(0.2f, 0.2f, 0.22f, 1);
	    shapes.rect(BAR_LEFT, BAR_BOTTOM, BAR_WIDTH, BAR_HEIGHT);
	    shapes.setColor(healthColor(ratio));
	    shapes.rect(BAR_LEFT, BAR_BOTTOM, BAR_WIDTH * ratio, BAR_HEIGHT);
	    shapes.end();
	
	    shapes.begin(ShapeRenderer.ShapeType.Line);
	    shapes.setColor(Color.TAN);
	    shapes.rect(BAR_LEFT, BAR_BOTTOM, BAR_WIDTH, BAR_HEIGHT);
	    shapes.end();
	
	    batch.setProjectionMatrix(screen);
	    batch.begin();
	    font.draw(batch, player.getHp() + " / " + player.getMaxHp(),
	            BAR_LEFT, BAR_BOTTOM + 14, BAR_WIDTH, Align.center, false);
	    batch.end();
	}
	
	/** Vert au-dessus de la moitié, orange au-dessus du quart, rouge en dessous. */
	private Color healthColor(float ratio) {
	    if (ratio > 0.5f) {
	        return Color.FOREST;
	    }
	    return ratio > 0.25f ? Color.ORANGE : Color.FIREBRICK;
	}
    

    /** Dessine le fond et le contour des cases, à partir de cette position. */
    private void drawSlots(float left, int count) {
        shapes.setProjectionMatrix(screen);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.2f, 0.2f, 0.22f, 1); // gris foncé
        for (int i = 0; i < count; i++) {
            shapes.rect(left + i * (SLOT + GAP), BOTTOM, SLOT, SLOT);
        }
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(Color.TAN);
        for (int i = 0; i < count; i++) {
            shapes.rect(left + i * (SLOT + GAP), BOTTOM, SLOT, SLOT);
        }
        shapes.end();
    }

    /** Image sprites/identifiant.png, chargée une seule fois, ou null si elle n'existe pas. */
    private TextureRegion iconOf(String itemId) {
        if (!icons.containsKey(itemId)) {
            FileHandle file = Gdx.files.internal("sprites/" + itemId + ".png");
            icons.put(itemId, file.exists() ? loadTrimmed(file) : null);
        }
        return icons.get(itemId);
    }

    /** Charge une image en ignorant le vide transparent autour du dessin. */
    private TextureRegion loadTrimmed(FileHandle file) {
        Pixmap pixels = new Pixmap(file);
        int left = pixels.getWidth(), top = pixels.getHeight(), right = -1, bottom = -1;
        for (int y = 0; y < pixels.getHeight(); y++) {
            for (int x = 0; x < pixels.getWidth(); x++) {
                if ((pixels.getPixel(x, y) & 0xFF) != 0) { // pixel non transparent
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        TextureRegion icon = right < 0 ? null // image entièrement vide
                : new TextureRegion(new Texture(pixels), left, top, right - left + 1, bottom - top + 1);
        pixels.dispose();
        return icon;
    }

    /** Libère la mémoire graphique, appelée par GameScreen. */
    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
        for (TextureRegion icon : icons.values()) {
            if (icon != null) {
                icon.getTexture().dispose();
            }
        }
    }
}
