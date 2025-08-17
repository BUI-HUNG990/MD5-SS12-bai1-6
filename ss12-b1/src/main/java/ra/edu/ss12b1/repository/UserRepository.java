package ra.edu.ss12b1.repository;


import ra.edu.ss12b1.model.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    User findByEmail(String email);
    List<User> findAll();

    Optional<User> findById(Long userId);
}
