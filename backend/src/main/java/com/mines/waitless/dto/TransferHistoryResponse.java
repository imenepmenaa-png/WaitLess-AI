package com.mines.waitless.dto;

import com.mines.waitless.entity.TransfertGuichet;

import java.time.LocalDateTime;
import java.util.List;

public record TransferHistoryResponse(List<Item> entrants, List<Item> sortants) {

    public record Item(String numero, String guichetOrigine, String guichetDestination,
                       String agent, String motif, boolean obligatoire, LocalDateTime date) {

        public static Item from(TransfertGuichet transfert) {
            return new Item(transfert.getTicket().getNumero(), transfert.getGuichetOrigine().getNumero(),
                    transfert.getGuichetDestination().getNumero(), transfert.getAgent().getNomComplet(),
                    transfert.getMotif(), transfert.isObligatoire(), transfert.getDateTransfert());
        }
    }
}
