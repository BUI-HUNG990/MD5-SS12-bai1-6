package ra.edu.ss12b1.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;
import ra.edu.ss12b1.model.entity.Post;

import java.util.List;

@Repository
@Transactional
public class PostRepository {

    @PersistenceContext
    private EntityManager entityManager;

    // Lấy danh sách bài viết của user, sắp xếp theo createdDate giảm dần
    public List<Post> findAllPost(long userId) {
        String jpql = "SELECT p FROM Post p WHERE p.user.id = :userId ORDER BY p.createdDate DESC";
        return entityManager.createQuery(jpql, Post.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    // Lưu mới post
    public void save(Post post) {
        entityManager.persist(post);
    }

    // Cập nhật post
    public void update(Post post) {
        entityManager.merge(post);
    }

    // Tìm post theo id
    public Post findById(Long id) {
        return entityManager.find(Post.class, id);
    }

    // Xóa post
    public void delete(Post post) {
        if (!entityManager.contains(post)) {
            post = entityManager.merge(post);
        }
        entityManager.remove(post);
    }

    // Kiểm tra post có tồn tại
    public boolean existsById(Long id) {
        return findById(id) != null;
    }

    // Lấy danh sách tất cả post của user (không sắp xếp)
    public List<Post> findByUserId(Long userId) {
        String jpql = "SELECT p FROM Post p WHERE p.user.id = :userId";
        return entityManager.createQuery(jpql, Post.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
