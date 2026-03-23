package com.springboot.repository;
 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.UserEntity;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Integer> {

    Optional<UserEntity> findByUserEmail(String email);

    boolean existsByUserEmail(String email);

    @Query("SELECT u FROM UserEntity u LEFT JOIN FETCH u.channel WHERE u.userEmail = :email AND u.userPassword = :password")
    Optional<UserEntity> validateUserWithChannel(@Param("email") String email, @Param("password") String password);
}