package com.mines.waitless.dto;

import com.mines.waitless.entity.Guichet;
import com.mines.waitless.entity.GuichetStatus;
import com.mines.waitless.entity.Service;

import java.util.List;

// Un guichet vu par un agent : le sien ou une destination de transfert
public record CounterSummaryResponse(Integer idGuichet, String numero, GuichetStatus statut,
                                     List<String> services, int enAttente) {

    public static CounterSummaryResponse from(Guichet guichet, int enAttente) {
        return new CounterSummaryResponse(guichet.getIdGuichet(), guichet.getNumero(), guichet.getStatut(),
                guichet.getServices().stream().map(Service::getNomService).sorted().toList(), enAttente);
    }
}
