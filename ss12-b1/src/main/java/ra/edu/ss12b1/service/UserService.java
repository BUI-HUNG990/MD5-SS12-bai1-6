package ra.edu.ss12b1.service;

import org.springframework.web.multipart.MultipartFile;
import ra.edu.ss12b1.model.entity.User;
import java.io.IOException;

public interface UserService {
    void register(User user, MultipartFile avatarFile) throws IOException;
    User findByEmail(String email);
    User login(String email, String password);
    void updateUser(Long userId, User userForm);

    void updateUser(Long userId, User userForm, MultipartFile avatarFile) throws IOException;
}
