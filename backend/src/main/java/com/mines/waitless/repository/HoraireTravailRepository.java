
package com.mines.waitless.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.HoraireTravail;

public interface HoraireTravailRepository extends JpaRepository<HoraireTravail, Integer> {

    List<HoraireTravail> findByService_IdService(String idService);
}
