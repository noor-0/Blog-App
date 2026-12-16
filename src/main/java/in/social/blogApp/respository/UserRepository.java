package in.social.blogApp.respository;

import in.social.blogApp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.parser.Entity;

public interface UserRepository extends JpaRepository<User, Long> {

}
