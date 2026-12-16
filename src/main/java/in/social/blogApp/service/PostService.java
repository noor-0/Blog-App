package in.social.blogApp.service;

import in.social.blogApp.entity.Post;
import in.social.blogApp.entity.Tag;
import in.social.blogApp.respository.PostRepository;
import in.social.blogApp.respository.TagRepository;
import org.springframework.stereotype.Service;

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
        Set<Tag> tagSet = saveTags(tags);
        post.setTags(tagSet);
        post.setCreated_at(Instant.now());
        post.setUpdated_at(Instant.now());
        post.setExcerpt(generateExcerpt(post.getContent()));

        if(post.isIs_published()){
            post.setPublished_at(Instant.now());
        }
        postRepository.save(post);
    }
    public Post getPost(Long id){
        Optional<Post> post = postRepository.findById(id);
        return post.orElse(null);
    }

    public List<Post> getAllPosts(){
        return postRepository.findAll();
    }

    public void deletePost(Long id){
        postRepository.deleteById(id);
    }

    public Set<Tag> saveTags(String tags){
        String[] tagNames = tags.split(",");
        Set<Tag> tagSet = new HashSet<>();
        for(String name : tagNames){
            Tag tag = tagRepository.findByName(name)
                    .orElseGet(() -> {
                        Tag newTag = new Tag();
                        newTag.setName(name.trim());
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

        return content.substring(0, 200) + "...";
    }
}
