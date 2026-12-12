package com.mines.waitless.dto;

import com.mines.waitless.entity.Guichet;

public record CounterSummaryResponse(Integer idGuichet, String numero) {

    public static CounterSummaryResponse from(Guichet guichet) {
        return new CounterSummaryResponse(guichet.getIdGuichet(), guichet.getNumero());
    }
}
