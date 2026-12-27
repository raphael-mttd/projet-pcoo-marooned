package fr.uca.marooned.engine.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Utilitaire interne d'ouverture de flux de ressources pour le moteur.
 * <p>
 * Recherche en priorité la ressource dans le classpath via le
 * {@link ClassLoader} du thread courant (en normalisant les séparateurs et en
 * testant avec ou sans le préfixe {@code "assets/"}), puis se replie sur le
 * système de fichiers via {@link FileInputStream} pour les tests locaux ou
 * fichiers externes.
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
final class ResourceStreamHelper {

    private static final String ASSETS_PREFIX = "assets/";

    private ResourceStreamHelper() {
        // Classe utilitaire non instanciable
    }

    /**
     * Contrat fonctionnel interne pour ouvrir un {@link InputStream} à l'intérieur
     * d'un bloc {@code try-with-resources}.
     */
    @FunctionalInterface
    interface StreamSupplier {
        /**
         * Ouvre un nouveau flux d'entrée.
         *
         * @return le flux ouvert
         * @throws IOException si l'ouverture échoue
         */
        InputStream open() throws IOException;
    }

    /**
     * Ouvre un flux de lecture vers une ressource identifiée par son chemin.
     *
     * @param resourcePath chemin de la ressource (classpath ou fichier local)
     * @return un {@link InputStream} ouvert que l'appelant doit fermer
     * @throws IOException si la ressource est introuvable dans le classpath et sur le disque
     */
    static InputStream openStream(String resourcePath) throws IOException {
        File directFile = new File(resourcePath);
        if (!directFile.isAbsolute()) {
            InputStream classpathStream = openFromClasspath(resourcePath);
            if (classpathStream != null) {
                return classpathStream;
            }
        }
        return new FileInputStream(directFile);
    }

    /**
     * Ouvre un flux de lecture vers une ressource identifiée par un {@link Path}.
     *
     * @param path chemin NIO vers la ressource
     * @return un {@link InputStream} ouvert que l'appelant doit fermer
     * @throws IOException si la ressource est introuvable dans le classpath et sur le disque
     */
    static InputStream openStream(Path path) throws IOException {
        if (!path.isAbsolute()) {
            InputStream classpathStream = openFromClasspath(path.toString());
            if (classpathStream != null) {
                return classpathStream;
            }
        }
        return new FileInputStream(path.toFile());
    }

    private static InputStream openFromClasspath(String resourcePath) {
        Set<String> candidates = buildClasspathCandidates(resourcePath);
        if (candidates.isEmpty()) {
            return null;
        }

        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        InputStream stream = findInClassLoader(contextLoader, candidates);
        if (stream != null) {
            return stream;
        }

        ClassLoader fallbackLoader = ResourceStreamHelper.class.getClassLoader();
        if (fallbackLoader != contextLoader) {
            return findInClassLoader(fallbackLoader, candidates);
        }
        return null;
    }

    private static InputStream findInClassLoader(ClassLoader classLoader, Set<String> candidates) {
        if (classLoader == null) {
            return null;
        }
        for (String candidate : candidates) {
            InputStream stream = classLoader.getResourceAsStream(candidate);
            if (stream != null) {
                return stream;
            }
        }
        return null;
    }

    private static Set<String> buildClasspathCandidates(String resourcePath) {
        String normalized = resourcePath.trim().replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.startsWith("./")) {
            normalized = normalized.substring(2);
        }

        Set<String> candidates = new LinkedHashSet<>();
        if (normalized.isEmpty()) {
            return candidates;
        }

        candidates.add(normalized);
        if (normalized.startsWith(ASSETS_PREFIX)) {
            String withoutPrefix = normalized.substring(ASSETS_PREFIX.length());
            if (!withoutPrefix.isEmpty()) {
                candidates.add(withoutPrefix);
            }
        } else {
            candidates.add(ASSETS_PREFIX + normalized);
        }
        return candidates;
    }
}
