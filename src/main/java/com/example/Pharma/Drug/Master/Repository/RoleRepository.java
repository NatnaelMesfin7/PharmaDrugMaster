package com.example.Pharma.Drug.Master.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Pharma.Drug.Master.Entity.Role;
import java.util.Optional;

public interface RoleRepository  extends JpaRepository<Role, Long>{

    Optional<Role> findByName(String name);

}
