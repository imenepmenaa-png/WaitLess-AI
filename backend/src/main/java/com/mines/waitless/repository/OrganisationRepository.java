
package com.mines.waitless.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.Organisation;

public interface OrganisationRepository
        extends JpaRepository<Organisation, Integer> {
}
