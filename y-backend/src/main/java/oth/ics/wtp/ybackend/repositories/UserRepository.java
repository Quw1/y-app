package oth.ics.wtp.ybackend.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import oth.ics.wtp.ybackend.entities.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
