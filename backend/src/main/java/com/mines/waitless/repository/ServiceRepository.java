
package com.mines.waitless.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.Service;

public interface ServiceRepository extends JpaRepository<Service, String> {

}
