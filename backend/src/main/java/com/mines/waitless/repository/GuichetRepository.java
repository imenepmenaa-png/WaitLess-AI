
package com.mines.waitless.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.mines.waitless.entity.Guichet;

public interface GuichetRepository extends JpaRepository<Guichet, Integer> {

    Optional<Guichet> findByAgent_Id(Long agentId);

    Optional<Guichet> findByNumero(String numero);

    // Destinations possibles d'un transfert
    java.util.List<Guichet> findByOrganisationAndActifTrueAndStatutAndIdGuichetNot(
            com.mines.waitless.entity.Organisation organisation,
            com.mines.waitless.entity.GuichetStatus statut, Integer idGuichet);

    @Query("select count(g) > 0 from Guichet g where g.organisation.idOrganisation = ?1 "
            + "and lower(g.numero) = lower(?2) and (?3 is null or g.idGuichet <> ?3)")
    boolean numeroUtilise(Integer organisationId, String numero, Integer idExclu);

    long countByActifTrueAndStatut(com.mines.waitless.entity.GuichetStatus statut);
}
