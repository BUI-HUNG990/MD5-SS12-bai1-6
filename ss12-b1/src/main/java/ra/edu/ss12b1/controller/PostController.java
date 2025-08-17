package ra.edu.ss12b1.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ra.edu.ss12b1.dto.PostDTO;
import ra.edu.ss12b1.model.entity.Post;
import ra.edu.ss12b1.model.entity.User;
import ra.edu.ss12b1.service.PostService;

@Controller
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostService postService;

    // Hiển thị danh sách bài viết
    @GetMapping
    public String postList(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("posts", postService.findAllPost(currentUser.getId()));
        return "postList";
    }

    // Hiển thị form thêm bài viết mới
    @GetMapping("/add")
    public String addPostForm(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("postDTO", new PostDTO());
        return "addPost";
    }

    // Xử lý thêm bài viết mới
    @PostMapping("/add")
    public String addPost(@ModelAttribute PostDTO postDTO,
                          HttpSession session,
                          Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (postDTO.getContent() == null || postDTO.getContent().trim().isEmpty()) {
            model.addAttribute("error", "Nội dung không được để trống!");
            return "addPost";
        }

        try {
            // Tạo Post entity từ PostDTO
            Post newPost = new Post();
            newPost.setContent(postDTO.getContent());
            newPost.setUser(currentUser);

            // Gọi service để lưu
            postService.createPost(newPost, postDTO.getImage());

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Có lỗi xảy ra khi lưu bài viết!");
            return "addPost";
        }

        return "redirect:/posts?success";
    }
    // Xóa bài viết
    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable("id") Long postId, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login"; // Bắt buộc phải đăng nhập
        }

        postService.deletePost(postId, currentUser.getId());
        return "redirect:/posts?deleted"; // Sau khi xóa quay về danh sách
    }
}
