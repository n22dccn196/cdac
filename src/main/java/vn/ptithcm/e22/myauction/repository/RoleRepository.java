package vn.ptithcm.e22.myauction.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.ptithcm.e22.myauction.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByName(String name);
}
