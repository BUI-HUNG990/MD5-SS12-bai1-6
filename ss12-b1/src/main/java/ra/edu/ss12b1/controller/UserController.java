package ra.edu.ss12b1.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ra.edu.ss12b1.model.entity.User;
import ra.edu.ss12b1.service.UserService;

import java.io.IOException;
import java.util.Map;

@Controller
@RequestMapping("/")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private Cloudinary cloudinary;

    // Hiển thị form đăng ký
    @GetMapping()
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // Xử lý đăng ký
    @PostMapping("/register")
    public String register(@ModelAttribute("user") User user,
                           @RequestPart("avatarFile") MultipartFile avatarFile,
                           Model model) {
        try {
            if (userService.findByEmail(user.getEmail()) != null) {
                model.addAttribute("error", "Email đã tồn tại!");
                return "register";
            }
            userService.register(user, avatarFile);
            return "redirect:/login?success";
        } catch (Exception e) {
            model.addAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
            return "register";
        }
    }

    // Hiển thị form đăng nhập
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("user", new User());
        return "login";
    }

    // Xử lý đăng nhập
    @PostMapping("/login")
    public String handleLogin(@RequestParam String email,
                              @RequestParam String password,
                              HttpSession session,
                              Model model) {
        User loggedInUser = userService.login(email, password);
        if (loggedInUser != null) {
            session.setAttribute("currentUser", loggedInUser);
            return "redirect:/posts";
        } else {
            model.addAttribute("error", "Email hoặc mật khẩu không đúng");
            return "login";
        }
    }

    // Hiển thị trang profile
    @GetMapping("/users")
    public String showProfile(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", currentUser);
        return "profile"; // profile.html
    }

    // Xử lý cập nhật thông tin người dùng
    @PostMapping("/users")
    public String updateProfile(@ModelAttribute("user") User userForm,
                                @RequestParam("avatarFile") MultipartFile avatarFile,
                                HttpSession session,
                                Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            // Nếu người dùng upload avatar mới
            if (!avatarFile.isEmpty()) {
                Map uploadResult = cloudinary.uploader().upload(avatarFile.getBytes(),
                        ObjectUtils.asMap("folder", "avatars"));
                userForm.setAvatar(uploadResult.get("secure_url").toString());
            } else {
                // Giữ lại avatar cũ
                userForm.setAvatar(currentUser.getAvatar());
            }

            // Cập nhật thông tin người dùng
            userService.updateUser(currentUser.getId(), userForm);

            // Cập nhật session
            session.setAttribute("currentUser", userForm);

            model.addAttribute("message", "Cập nhật thông tin thành công!");
            model.addAttribute("user", userForm);

        } catch (IOException e) {
            model.addAttribute("error", "Upload avatar thất bại: " + e.getMessage());
            model.addAttribute("user", userForm);
        }

        return "profile";
    }
}
