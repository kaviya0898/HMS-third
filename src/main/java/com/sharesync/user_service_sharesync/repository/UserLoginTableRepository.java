package com.sharesync.user_service_sharesync.repository;

import com.sharesync.user_service_sharesync.model.UserLoginTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserLoginTableRepository extends JpaRepository<UserLoginTable,Long> {
    boolean existsByUserMailId(String userMailId);

    Optional<UserLoginTable> findByUserMailId(String mailId);

}
