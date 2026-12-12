package com.mines.waitless.repository;

import com.mines.waitless.entity.Guichet;
import com.mines.waitless.entity.TransfertGuichet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransfertGuichetRepository extends JpaRepository<TransfertGuichet, Long> {

    List<TransfertGuichet> findByGuichetDestinationOrderByDateTransfertDesc(Guichet guichet);

    List<TransfertGuichet> findByGuichetOrigineOrderByDateTransfertDesc(Guichet guichet);

    long countByDateTransfertGreaterThanEqualAndDateTransfertBefore(
            java.time.LocalDateTime debut, java.time.LocalDateTime fin);
}
