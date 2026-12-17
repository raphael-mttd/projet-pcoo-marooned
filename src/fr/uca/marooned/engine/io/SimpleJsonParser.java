package fr.uca.marooned.engine.io;

import fr.uca.marooned.engine.exception.DataParsingException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Analyseur syntaxique JSON autonome basé uniquement sur le JDK standard.
 * <p>
 * Permet de convertir un document JSON valide en structures Java dynamiques
 * ({@code Map<String, Object>}, {@code List<Object>}, {@code String},
 * {@code Number}, {@code Boolean}, {@code null}) sans dépendance externe
 * et sans recourir à des {@code enum} ou instructions {@code switch/case}.
 * </p>
 *
 * @author Développeur 1 (Équipe Marooned)
 * @version 1.0
 */
final class SimpleJsonParser {

    private static final Map<Character, Character> ESCAPE_MAP = createEscapeMap();

    private final String input;
    private int index;

    private SimpleJsonParser(String input) {
        this.input = input;
        this.index = 0;
    }

    /**
     * Analyse une chaîne JSON complète et retourne la valeur racine.
     *
     * @param json contenu textuel au format JSON
     * @return l'objet Java correspondant à la racine JSON
     * @throws DataParsingException si le document est vide ou syntaxiquement invalide
     */
    static Object parse(String json) throws DataParsingException {
        if (json == null || json.trim().isEmpty()) {
            throw new DataParsingException("Le contenu JSON est vide.");
        }
        String normalized = json.charAt(0) == '\uFEFF' ? json.substring(1) : json;
        SimpleJsonParser parser = new SimpleJsonParser(normalized);
        parser.skipWhitespace();
        Object value = parser.parseValue();
        parser.skipWhitespace();
        if (!parser.isAtEnd()) {
            throw parser.syntaxError("Caractères inattendus après la fin du document JSON");
        }
        return value;
    }

    private static Map<Character, Character> createEscapeMap() {
        Map<Character, Character> map = new HashMap<>();
        map.put('"', '"');
        map.put('\\', '\\');
        map.put('/', '/');
        map.put('b', '\b');
        map.put('f', '\f');
        map.put('n', '\n');
        map.put('r', '\r');
        map.put('t', '\t');
        return Collections.unmodifiableMap(map);
    }

    private Object parseValue() throws DataParsingException {
        skipWhitespace();
        if (isAtEnd()) {
            throw syntaxError("Fin de document inattendue lors de la lecture d'une valeur");
        }
        char current = peek();
        if (current == '{') {
            return parseObject();
        }
        if (current == '[') {
            return parseArray();
        }
        if (current == '"') {
            return parseString();
        }
        if (current == 't' || current == 'f') {
            return parseBoolean();
        }
        if (current == 'n') {
            return parseNull();
        }
        if (current == '-' || isDigit(current)) {
            return parseNumber();
        }
        throw syntaxError("Jeton JSON inattendu '" + current + "'");
    }

    private Map<String, Object> parseObject() throws DataParsingException {
        expect('{');
        Map<String, Object> object = new LinkedHashMap<>();
        skipWhitespace();
        if (peekIf('}')) {
            return object;
        }
        while (true) {
            skipWhitespace();
            if (isAtEnd() || peek() != '"') {
                throw syntaxError("Clé de type chaîne attendue dans l'objet JSON");
            }
            String key = parseString();
            skipWhitespace();
            expect(':');
            Object value = parseValue();
            object.put(key, value);
            skipWhitespace();
            if (peekIf('}')) {
                return object;
            }
            expect(',');
        }
    }

    private List<Object> parseArray() throws DataParsingException {
        expect('[');
        List<Object> array = new ArrayList<>();
        skipWhitespace();
        if (peekIf(']')) {
            return array;
        }
        while (true) {
            array.add(parseValue());
            skipWhitespace();
            if (peekIf(']')) {
                return array;
            }
            expect(',');
        }
    }

    private String parseString() throws DataParsingException {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (!isAtEnd()) {
            char c = advance();
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                sb.append(parseEscape());
            } else if (c < 0x20) {
                throw syntaxError("Caractère de contrôle non échappé dans une chaîne JSON");
            } else {
                sb.append(c);
            }
        }
        throw syntaxError("Chaîne JSON non fermée");
    }

    private char parseEscape() throws DataParsingException {
        if (isAtEnd()) {
            throw syntaxError("Séquence d'échappement incomplète en fin de fichier");
        }
        char esc = advance();
        Character mapped = ESCAPE_MAP.get(esc);
        if (mapped != null) {
            return mapped;
        }
        if (esc == 'u') {
            if (index + 4 > input.length()) {
                throw syntaxError("Séquence Unicode \\uXXXX incomplète");
            }
            String hex = input.substring(index, index + 4);
            index += 4;
            try {
                return (char) Integer.parseInt(hex, 16);
            } catch (NumberFormatException e) {
                throw new DataParsingException(
                        "Séquence Unicode invalide '\\u" + hex + "' à l'index " + (index - 4), e);
            }
        }
        throw syntaxError("Séquence d'échappement invalide '\\" + esc + "'");
    }

    private Boolean parseBoolean() throws DataParsingException {
        if (input.startsWith("true", index)) {
            index += 4;
            return Boolean.TRUE;
        }
        if (input.startsWith("false", index)) {
            index += 5;
            return Boolean.FALSE;
        }
        throw syntaxError("Booléen JSON invalide");
    }

    private Object parseNull() throws DataParsingException {
        if (input.startsWith("null", index)) {
            index += 4;
            return null;
        }
        throw syntaxError("Valeur 'null' attendue");
    }

    private Number parseNumber() throws DataParsingException {
        int start = index;
        if (peek() == '-') {
            advance();
        }
        if (isAtEnd() || !isDigit(peek())) {
            throw syntaxError("Nombre JSON invalide");
        }
        if (peek() == '0') {
            advance();
            if (!isAtEnd() && isDigit(peek())) {
                throw syntaxError("Zéro non significatif interdit dans un nombre JSON");
            }
        } else {
            consumeDigits();
        }

        boolean isDecimal = false;
        if (!isAtEnd() && peek() == '.') {
            isDecimal = true;
            advance();
            if (isAtEnd() || !isDigit(peek())) {
                throw syntaxError("Chiffres attendus après le séparateur décimal");
            }
            consumeDigits();
        }

        if (!isAtEnd() && (peek() == 'e' || peek() == 'E')) {
            isDecimal = true;
            advance();
            if (!isAtEnd() && (peek() == '+' || peek() == '-')) {
                advance();
            }
            if (isAtEnd() || !isDigit(peek())) {
                throw syntaxError("Exposant invalide dans un nombre JSON");
            }
            consumeDigits();
        }

        String raw = input.substring(start, index);
        try {
            if (!isDecimal) {
                return Long.valueOf(raw);
            }
            return Double.valueOf(raw);
        } catch (NumberFormatException e) {
            try {
                return Double.valueOf(raw);
            } catch (NumberFormatException nested) {
                throw new DataParsingException("Nombre JSON hors limites : " + raw, nested);
            }
        }
    }

    private void consumeDigits() {
        while (!isAtEnd() && isDigit(peek())) {
            advance();
        }
    }

    private void skipWhitespace() {
        while (!isAtEnd()) {
            char c = peek();
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                advance();
            } else {
                break;
            }
        }
    }

    private void expect(char expected) throws DataParsingException {
        if (isAtEnd() || peek() != expected) {
            throw syntaxError("Caractère '" + expected + "' attendu");
        }
        advance();
    }

    private boolean peekIf(char expected) {
        if (!isAtEnd() && peek() == expected) {
            advance();
            return true;
        }
        return false;
    }

    private char peek() {
        return input.charAt(index);
    }

    private char advance() {
        return input.charAt(index++);
    }

    private boolean isAtEnd() {
        return index >= input.length();
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private DataParsingException syntaxError(String message) {
        return new DataParsingException(message + " à l'index " + index + ".");
    }
}
