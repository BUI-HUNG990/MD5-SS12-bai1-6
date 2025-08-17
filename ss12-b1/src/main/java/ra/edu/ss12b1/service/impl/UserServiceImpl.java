package ra.edu.ss12b1.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ra.edu.ss12b1.model.entity.User;
import ra.edu.ss12b1.repository.UserRepository;
import ra.edu.ss12b1.service.UserService;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public void register(User user, MultipartFile avatarFile) throws IOException {
        if (avatarFile != null && !avatarFile.isEmpty()) {
            Map uploadResult = cloudinary.uploader().upload(
                    avatarFile.getBytes(),
                    ObjectUtils.asMap("folder", "avatars")
            );
            user.setAvatar((String) uploadResult.get("secure_url"));
        }
        userRepository.save(user);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User login(String email, String password) {
        User u = userRepository.findByEmail(email);
        return (u != null && u.getPassword().equals(password)) ? u : null;
    }

    @Override
    public void updateUser(Long userId, User userForm) {

    }

    @Override
    public void updateUser(Long userId, User userForm, MultipartFile avatarFile) throws IOException {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Cập nhật thông tin cơ bản
            user.setFullName(userForm.getFullName());
            user.setEmail(userForm.getEmail());
            user.setPhone(userForm.getPhone());

            // Upload avatar nếu có
            if (avatarFile != null && !avatarFile.isEmpty()) {
                Map uploadResult = cloudinary.uploader().upload(
                        avatarFile.getBytes(),
                        ObjectUtils.asMap("folder", "avatars")
                );
                user.setAvatar((String) uploadResult.get("secure_url"));
            }

            userRepository.save(user);
        }
    }
}
