package fr.uca.marooned.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import fr.uca.marooned.controller.DialogView;

import java.util.List;

/** Boîte de dialogue affichée en bas de l'écran. */
public class DialogBox implements DialogView, Disposable {
    private static final float MARGIN = 16;
    private static final float WIDTH = 608;
    private static final float HEIGHT = 110;
    private static final float PADDING = 12;

    private final SpriteBatch batch = new SpriteBatch(); //dessine image et texte
    private final ShapeRenderer shapes = new ShapeRenderer(); // dessine des formes(le fond)
    private final BitmapFont font = new BitmapFont(); //police
    private final Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, 640, 480);

    private String speaker; // celui qui parle
    private List<String> lines; //les repliques
    private int index; //LA replique affiché
    private boolean question; // attend un oui ou un non
    private List<String> answers = List.of(); // réponses numérotées, vide s'il n'y en a pas

    @Override
    public void open(String speaker, List<String> lines) { //memorise qui parle et quoi
        if (lines.isEmpty()) {
            return;
        }
        this.speaker = speaker;
        this.lines = lines;
        this.index = 0;
        this.question = false;
        this.answers = List.of();
    }

    /** Affiche une question, avec les touches pour répondre. */
    @Override
    public void ask(String speaker, String question) {
        open(speaker, List.of(question));
        this.question = true;
    }

    /** Affiche une question et ses réponses, numérotées à partir de 1. */
    @Override
    public void choose(String speaker, String question, List<String> answers) {
        open(speaker, List.of(question));
        this.answers = List.copyOf(answers);
    }

    /** Passe à la réplique suivante, et ferme après la dernière. */
    @Override
    public void advance() {
        if (isOpen() && ++index >= lines.size()) {
            lines = null; // ferme la boite
        }
    }

    @Override
    public boolean isOpen() { //sert a bloquer edward
        return lines != null;
    }

    public void render() {
        if (!isOpen()) {
            return;
        }
        drawBackground(MARGIN, MARGIN, WIDTH, HEIGHT);

        float textX = MARGIN + PADDING;
        float textWidth = WIDTH - 2 * PADDING;
        batch.setProjectionMatrix(screen);
        batch.begin();
        font.setColor(Color.YELLOW);
        font.draw(batch, speaker, textX, MARGIN + HEIGHT - PADDING);
        font.setColor(Color.WHITE);
        font.draw(batch, lines.get(index), textX, MARGIN + HEIGHT - 36, textWidth, Align.left, true);
        for (int i = 0; i < answers.size(); i++) {
            font.draw(batch, (i + 1) + " : " + answers.get(i), textX + i * textWidth / 3, MARGIN + 50);
        }
        font.draw(batch, keysHint(), textX, MARGIN + 22, textWidth, Align.right, false);
        batch.end();
    }

    /** Les touches utiles pour ce qui est affiché. */
    private String keysHint() {
        if (!answers.isEmpty()) {
            return "X : partir";
        }
        return question ? "E : accepter      X : refuser" : "E : suite";
    }

    /** Petite indication, par exemple « E : Parler à Barnaby ». */
    public void renderPrompt(String text) {
        drawBackground(170, MARGIN, 300, 28);
        batch.setProjectionMatrix(screen);
        batch.begin();
        font.setColor(Color.WHITE);
		font.draw(batch, text, 170, MARGIN + 19, 300, Align.center, false);
        batch.end();
    }

    private void drawBackground(float x, float y, float width, float height) {
        shapes.setProjectionMatrix(screen);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.08f, 0.06f, 0.05f, 1);
        shapes.rect(x, y, width, height);
        shapes.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
    }
}
