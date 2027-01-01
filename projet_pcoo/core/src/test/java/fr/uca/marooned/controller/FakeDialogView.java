package fr.uca.marooned.controller;

import java.util.List;

/** Remplace DialogBox dans les tests : même comportement, mais sans rien dessiner. */
class FakeDialogView implements DialogView {
    private String speaker;
    private List<String> lines; // null quand la boîte est fermée
    private int index;
    private List<String> answers = List.of(); // réponses de la dernière question à choix

    @Override
    public void open(String speaker, List<String> lines) {
        this.speaker = speaker;
        this.lines = lines;
        this.index = 0;
    }

    @Override
    public void ask(String speaker, String question) {
        open(speaker, List.of(question));
    }

    @Override
    public void choose(String speaker, String question, List<String> answers) {
        open(speaker, List.of(question));
        this.answers = answers;
    }

    @Override
    public void advance() {
        if (isOpen() && ++index >= lines.size()) {
            lines = null;
        }
    }

    @Override
    public boolean isOpen() {
        return lines != null;
    }

    List<String> getAnswers() {
        return answers;
    }

    String getSpeaker() {
        return speaker;
    }

    String getLine() {
        return lines.get(index);
    }
}
