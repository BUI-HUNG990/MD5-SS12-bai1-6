package ra.edu.ss12b1.service;

import org.springframework.web.multipart.MultipartFile;
import ra.edu.ss12b1.model.entity.Post;

import java.io.IOException;
import java.util.List;

public interface PostService {
    List<Post> findAllPost(long userId);
    void createPost(Post post, MultipartFile imageFile) throws IOException;
    void deletePost(Long postId, Long userId);
}

