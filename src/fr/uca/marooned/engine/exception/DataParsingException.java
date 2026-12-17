package fr.uca.marooned.engine.exception;

/**
 * Exception vérifiée signalant une erreur lors de la lecture ou de l'analyse
 * d'un fichier de données externe (JSON).
 * <p>
 * Elle est notamment levée lorsqu'un fichier de configuration (objets,
 * dialogues) est introuvable, syntaxiquement invalide ou ne contient pas
 * un champ requis par le contrat d'interface.
 * </p>
 *
 * @author Développeur 1 (Équipe Marooned)
 * @version 1.0
 */
public class DataParsingException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Construit une nouvelle exception de parsing avec un message descriptif.
     *
     * @param message le message détaillant l'erreur de lecture, de format ou le champ manquant
     */
    public DataParsingException(String message) {
        super(message);
    }

    /**
     * Construit une nouvelle exception de parsing avec un message descriptif
     * et l'exception d'origine ayant provoqué l'échec.
     *
     * @param message le message détaillant l'erreur de lecture, de format ou le champ manquant
     * @param cause   l'exception sous-jacente à l'origine de cette erreur
     */
    public DataParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
