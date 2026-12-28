package fr.uca.marooned.model;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

public class MoveStrategyRegistry {
    private final Map<String, Supplier<MoveStrategy>> suppliers = new HashMap<>();

    public void register(String key, Supplier<MoveStrategy> supplier) {
        if (key == null || key.isBlank() || supplier == null) {
            throw new IllegalArgumentException("Clé ou fournisseur invalide");
        }
        suppliers.put(key.trim().toLowerCase(Locale.ROOT), supplier);
    }

    public MoveStrategy resolve(String key) {
        if (key == null || key.isBlank()) {
            return new StationaryMoveStrategy();
        }
        Supplier<MoveStrategy> supplier = suppliers.get(key.trim().toLowerCase(Locale.ROOT));
        if (supplier == null) {
            throw new IllegalArgumentException("Stratégie non enregistrée : " + key);
        }
        return supplier.get();
    }
}