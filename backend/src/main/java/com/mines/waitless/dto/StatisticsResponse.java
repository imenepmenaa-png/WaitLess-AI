package com.mines.waitless.dto;

import java.util.List;

// Chiffres du jour (sauf clients et guichets actifs). Les temps sont en minutes,
// et valent null tant qu'aucune donnée ne permet de les calculer.
public record StatisticsResponse(long clients, long guichetsActifs, long ticketsDuJour, long enAttente,
                                 long termines, long transferts, Double tempsMoyenAttente,
                                 Double tempsMoyenTraitement, List<ServiceStats> services,
                                 List<HourStats> affluenceParHeure) {

    public record ServiceStats(String idService, String nomService, long ticketsDuJour, long enAttente,
                               long termines, Double tempsMoyenAttente, Double tempsMoyenTraitement) {
    }

    public record HourStats(int heure, long tickets) {
    }
}
