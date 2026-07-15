package com.aejimenezdev.authService.repository;

import com.aejimenezdev.authService.model.ERole;
import com.aejimenezdev.authService.model.Role;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends CrudRepository<Role, Long> {
    Optional<Role> findByName(ERole name);
}
