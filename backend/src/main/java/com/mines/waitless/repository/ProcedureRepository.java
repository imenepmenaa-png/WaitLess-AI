
package com.mines.waitless.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.Procedure;

public interface ProcedureRepository extends JpaRepository<Procedure, Integer> {
}
