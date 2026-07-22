package abdisalan.c1230130.Repository;

import abdisalan.c1230130.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Challenge 2 (Rule 3): check if email already exists
    boolean existsByEmail(String email);

    // Challenge 4 (Rule 4): check duplicate email excluding the current user id
    boolean existsByEmailAndIdNot(String email, Long id);
}
