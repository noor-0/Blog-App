package in.social.blogApp.respository;

import in.social.blogApp.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HomeRepository extends JpaRepository<Post, Long> {
}
