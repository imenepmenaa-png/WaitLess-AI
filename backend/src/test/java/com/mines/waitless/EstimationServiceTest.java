package com.mines.waitless;

import com.mines.waitless.dto.Estimation;
import com.mines.waitless.entity.GuichetStatus;
import com.mines.waitless.repository.GuichetRepository;
import com.mines.waitless.service.EstimationService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Le service Python est remplacé par un petit serveur HTTP local
class EstimationServiceTest {

    private Estimation estimer(String reponseIa) throws Exception {
        HttpServer ia = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        ia.createContext("/predict", echange -> {
            byte[] corps = reponseIa.getBytes();
            echange.getResponseHeaders().add("Content-Type", "application/json");
            echange.sendResponseHeaders(200, corps.length);
            echange.getResponseBody().write(corps);
            echange.close();
        });
        ia.start();
        try {
            GuichetRepository guichets = mock(GuichetRepository.class);
            when(guichets.countByActifTrueAndStatutAndServices_IdService(GuichetStatus.OPEN, "s1")).thenReturn(2L);
            com.mines.waitless.entity.Service service = new com.mines.waitless.entity.Service();
            service.setIdService("s1");
            service.setDureeMoyenneMinutes(10);
            return new EstimationService(guichets, "http://localhost:" + ia.getAddress().getPort())
                    .estimer(service, 3);
        } finally {
            ia.stop(0);
        }
    }

    @Test
    void usesThePredictionWhenAvailable() throws Exception {
        assertThat(estimer("{\"disponible\":true,\"minutes\":17,\"exemples\":50}"))
                .isEqualTo(new Estimation(17, "IA"));
    }

    @Test
    void fallsBackWhenDataIsInsufficient() throws Exception {
        assertThat(estimer("{\"disponible\":false,\"raison\":\"x\"}"))
                .isEqualTo(new Estimation(15, "SIMPLE"));
    }
}
