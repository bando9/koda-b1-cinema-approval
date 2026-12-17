package com.koda.kodaticket.auth.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.auth.models.Role;

public interface RoleRepository extends JpaRepository<Role, String> {

}
