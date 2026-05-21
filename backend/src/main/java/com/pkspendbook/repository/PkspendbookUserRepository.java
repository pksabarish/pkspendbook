package com.pkspendbook.repository;

import com.pkspendbook.entity.PkspendbookUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PkspendbookUserRepository extends JpaRepository<PkspendbookUser, Long> {

    Optional<PkspendbookUser> findByGoogleId(String googleId);

    Optional<PkspendbookUser> findByWhatsappNumber(String whatsappNumber);
}
