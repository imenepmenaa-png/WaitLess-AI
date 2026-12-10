
package com.mines.waitless.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.RendezVous;

public interface RendezVousRepository
        extends JpaRepository<RendezVous, Integer> {

    List<RendezVous>
        findByUtilisateur_IdOrderByDateRendezVousDescHeureDebutDesc(
                Long utilisateurId
        );
}
