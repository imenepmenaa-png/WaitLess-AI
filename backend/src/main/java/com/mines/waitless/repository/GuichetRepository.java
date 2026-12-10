
package com.mines.waitless.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.Guichet;

public interface GuichetRepository extends JpaRepository<Guichet, Integer> {

    Optional<Guichet> findByAgent_Id(Long agentId);

    Optional<Guichet> findByNumero(String numero);
}
