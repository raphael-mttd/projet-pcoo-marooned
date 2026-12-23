package fr.uca.marooned.engine.exception;

/**
 * Exception vérifiée signalant une erreur lors du chargement ou de la
 * validation d'une carte Tiled ({@code .tmx}).
 * <p>
 * Elle est notamment levée lorsqu'une carte est introuvable, corrompue ou
 * ne respecte pas les conventions de calques ({@code Ground},
 * {@code Collisions}, {@code Entities}) et de propriétés définies dans le
 * contrat d'interface.
 * </p>
 *
 * @author Développeur 1 (Équipe Marooned)
 * @version 1.0
 */
public class MapLoadingException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Construit une nouvelle exception de chargement de carte avec un message descriptif.
     *
     * @param message le message détaillant l'anomalie détectée sur la carte Tiled
     */
    public MapLoadingException(String message) {
        super(message);
    }

    /**
     * Construit une nouvelle exception de chargement de carte avec un message
     * descriptif et l'exception d'origine ayant provoqué l'échec.
     *
     * @param message le message détaillant l'anomalie détectée sur la carte Tiled
     * @param cause   l'exception sous-jacente à l'origine de cette erreur
     */
    public MapLoadingException(String message, Throwable cause) {
        super(message, cause);
    }
}
