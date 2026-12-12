
package com.mines.waitless.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.mines.waitless.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("select count(a) > 0 from Administrateur a")
    boolean existsAdministrateur();

    @Query("select a from AgentGuichet a order by a.nomComplet")
    java.util.List<com.mines.waitless.entity.AgentGuichet> findAgents();

    @Query("select count(a) > 0 from AgentGuichet a where a.matricule = ?1 and (?2 is null or a.id <> ?2)")
    boolean matriculeUtilise(String matricule, Long idExclu);

    @Query("select count(c) from Citoyen c")
    long countClients();
}
