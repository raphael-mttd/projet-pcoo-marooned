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
import fr.uca.marooned.model.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/** Informations affichées en permanence : pour l'instant, l'inventaire. */
public class Hud implements Disposable {
    private static final float SLOT = 40; // taille d'une case
    private static final float GAP = 6; // espace entre deux cases
    private static final float ICON = 30; // taille de l'objet dans la case
    private static final float LEFT = 10;
    private static final float BAR_WIDTH = 150; // barre de vie
    private static final float BAR_HEIGHT = 18;
    private static final float BAR_LEFT = (640 - BAR_WIDTH) / 2; // centrée
    private static final float BAR_BOTTOM = 480 - 10 - BAR_HEIGHT; // en haut de l'écran (y part du bas)
    private static final float BOTTOM = 480 - 10 - SLOT; // inventaire, en haut à gauche

    private final SpriteBatch batch = new SpriteBatch(); // dessine les images et le texte
    private final ShapeRenderer shapes = new ShapeRenderer(); // dessine les cadres
    private final BitmapFont font = new BitmapFont(); // police intégrée de LibGDX
    private final Map<String, TextureRegion> icons = new HashMap<>(); // images déjà chargées
    // Repère fixe de 640 x 480 : le HUD ne bouge pas avec la caméra
    private final Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, 640, 480);

    /** Appelée à chaque image : dessine une case par objet possédé. */
    public void render(Player player) {
		drawHealthBar(player);
        // TreeMap : trié par identifiant, donc les cases ne changent pas d'ordre
        Map<String, Integer> inventory = new TreeMap<>(player.getInventorySnapshot());
        drawSlots(inventory.size());

        batch.setProjectionMatrix(screen);
        batch.begin();
        float x = LEFT;
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            TextureRegion icon = iconOf(entry.getKey());
            if (icon != null) {
                // Agrandi pour remplir la case, sans déformer, puis centré
                float scale = ICON / Math.max(icon.getRegionWidth(), icon.getRegionHeight());
                float width = icon.getRegionWidth() * scale;
                float height = icon.getRegionHeight() * scale;
                batch.draw(icon, x + (SLOT - width) / 2, BOTTOM + (SLOT - height) / 2, width, height);
            }
            // Quantité en bas à droite de la case
            font.draw(batch, "x" + entry.getValue(), x, BOTTOM + 15, SLOT - 3, Align.right, false);
            x += SLOT + GAP; // case suivante
        }
        batch.end();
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
    

    /** Dessine le fond et le contour des cases. */
    private void drawSlots(int count) {
        shapes.setProjectionMatrix(screen);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.2f, 0.2f, 0.22f, 1); // gris foncé
        for (int i = 0; i < count; i++) {
            shapes.rect(LEFT + i * (SLOT + GAP), BOTTOM, SLOT, SLOT);
        }
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(Color.TAN);
        for (int i = 0; i < count; i++) {
            shapes.rect(LEFT + i * (SLOT + GAP), BOTTOM, SLOT, SLOT);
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
