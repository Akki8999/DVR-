package com.Doritech.Dahua.Repository;

import com.Doritech.Dahua.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailId(String username);

    Optional<User>findByPhoneNumber(String phoneNumber);
}
