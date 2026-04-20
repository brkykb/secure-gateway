package com.example.secure_gateway.repository;

import com.example.secure_gateway.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;




public interface UserRepository extends JpaRepository<User, Long>{

    Optional<User> findByUsername(String username);

    Optional<String> findEmailByUsername(String username);
    
}




