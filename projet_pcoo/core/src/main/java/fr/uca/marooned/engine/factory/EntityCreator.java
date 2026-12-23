package fr.uca.marooned.engine.factory;

import fr.uca.marooned.engine.exception.MapLoadingException;
import fr.uca.marooned.model.Entity;

/**
 * Interface fonctionnelle chargée d'instancier une {@link Entity} concrète
 * à partir des données brutes d'un objet Tiled.
 * <p>
 * Permet d'enregistrer dynamiquement de nouveaux créateurs dans
 * {@link EntityFactory} sans recourir à des énumérations ou des blocs
 * {@code switch/case}.
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
@FunctionalInterface
public interface EntityCreator {

    /**
     * Crée une entité du modèle à partir des propriétés Tiled fournies.
     *
     * @param data données et propriétés personnalisées de l'objet Tiled
     * @return l'entité instanciée
     * @throws MapLoadingException si une propriété obligatoire manque ou est invalide
     */
    Entity create(TiledObjectData data) throws MapLoadingException;
}
