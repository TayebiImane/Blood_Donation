package com.lifelink.app.core;

import com.lifelink.app.models.BloodRequest;
import java.util.ArrayList;
import java.util.List;

public class BloodRequestCache {

    // Singleton
    private static BloodRequestCache instance;

    // Liste des annonces mises en cache
    private List<BloodRequest> cachedRequests;

    private BloodRequestCache() {
        cachedRequests = new ArrayList<>();
    }

    public static BloodRequestCache getInstance() {
        if (instance == null) {
            synchronized (BloodRequestCache.class) {
                if (instance == null) {
                    instance = new BloodRequestCache();
                }
            }
        }
        return instance;
    }

    // Remplacer tout le cache
    public void setRequests(List<BloodRequest> requests) {
        cachedRequests.clear();
        if (requests != null) {
            cachedRequests.addAll(requests);
        }
    }

    // Récupérer toutes les annonces
    public List<BloodRequest> getRequests() {
        return new ArrayList<>(cachedRequests); // copie pour éviter modification directe
    }

    // Vérifier si le cache est vide
    public boolean isEmpty() {
        return cachedRequests.isEmpty();
    }

    // Vider le cache
    public void clear() {
        cachedRequests.clear();
    }

    // Récupérer uniquement les annonces CRITICAL (optionnel)
    public List<BloodRequest> getCriticalRequests() {
        List<BloodRequest> critical = new ArrayList<>();
        for (BloodRequest r : cachedRequests) {
            if (r.getUrgentLevel() != null && r.getUrgentLevel().name().equals("CRITICAL")) {
                critical.add(r);
            }
        }
        return critical;
    }
}
