package in.social.blogApp.service;

import in.social.blogApp.entity.Post;
import in.social.blogApp.entity.Tag;
import in.social.blogApp.entity.User;
import in.social.blogApp.respository.PostRepository;
import in.social.blogApp.respository.TagRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

@Service
public class PostService {
    PostRepository postRepository;
    TagRepository tagRepository;

    public PostService(PostRepository postRepository, TagRepository tagRepository) {
        this.postRepository = postRepository;
        this.tagRepository = tagRepository;
    }

    public void save(Post post, String tags){
        post.setId(null);
        Set<Tag> tagSet = saveTags(tags);
        post.setTags(tagSet);
        post.setCreated_at(Instant.now());
        post.setUpdated_at(Instant.now());
        post.setExcerpt(generateExcerpt(post.getContent()));
        post.setIs_published(true);
        post.setPublished_at(Instant.now());
        postRepository.save(post);
    }

    @Transactional
    public void update(Long id, Post newPost, String tags, boolean isAdmin){
        Post post = getPost(id);
        post.setTitle(newPost.getTitle());
        post.setContent(newPost.getContent());
        post.setExcerpt(generateExcerpt(newPost.getContent()));
        post.setTags(saveTags(tags));
        post.setUpdated_at(Instant.now());

        if (isAdmin) {
            post.setAuthor(newPost.getAuthor());
        }
    }

    public Post getPost(Long id){
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    public List<Post> getAllPosts(){
        return postRepository.findAll();
    }

    public void deletePost(Long id){
        postRepository.deleteById(id);
    }

    public boolean isOwner(Post post, User user){
        return user != null && user.getName().equals(post.getAuthor());
    }

    public boolean canManage(Post post, User user){
        return user != null && (user.isAdmin() || isOwner(post, user));
    }

    public Set<Tag> saveTags(String tags){
        String[] tagNames = tags.split(",");
        Set<Tag> tagSet = new HashSet<>();
        for(String tagName : tagNames){
            String name = tagName.trim();
            if (name.isEmpty()) {
                continue;
            }

            Tag tag = tagRepository.findByName(name)
                    .orElseGet(() -> {
                        Tag newTag = new Tag();
                        newTag.setName(name);
                        return tagRepository.save(newTag);
                    });

            tagSet.add(tag);
        }
        return tagSet;
    }

    private String generateExcerpt(String content) {
        if (content == null || content.isBlank()) {
            return "";
        }
        if (content.length() <= 200) {
            return content;
        }

        int lastSpace = 0;
        for(int i = 0;i< 200; i++){
            if(content.charAt(i) == ' '){
                lastSpace = i+1;
            }
        }

        return content.substring(0, lastSpace) + "...";
    }
}
