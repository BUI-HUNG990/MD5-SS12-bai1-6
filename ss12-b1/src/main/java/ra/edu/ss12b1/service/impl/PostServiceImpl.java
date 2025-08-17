package ra.edu.ss12b1.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ra.edu.ss12b1.model.entity.Post;
import ra.edu.ss12b1.repository.PostRepository;
import ra.edu.ss12b1.service.PostService;

import java.io.IOException;
import java.util.List;
import java.util.Map;


@Service
public class PostServiceImpl implements PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public List<Post> findAllPost(long userId) {
        return postRepository.findAllPost(userId);
    }

    @Override
    public void createPost(Post post, MultipartFile imageFile) throws IOException {
        if (!imageFile.isEmpty()) {
            Map uploadResult = cloudinary.uploader().upload(imageFile.getBytes(),
                    ObjectUtils.asMap("folder", "posts"));
            post.setImage(uploadResult.get("secure_url").toString());
        }
        postRepository.save(post);
    }
    @Override
    public void deletePost(Long postId, Long userId) {
        Post post = postRepository.findById(postId); // trả về Post trực tiếp
        if (post != null && post.getUser().getId().equals(userId)) {
            postRepository.delete(post);
        }
    }


}

