package in.social.blogApp.service;

import in.social.blogApp.entity.Post;
import in.social.blogApp.entity.Tag;
import in.social.blogApp.respository.PostRepository;
import in.social.blogApp.respository.TagRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class HomeService {
    private static final int PAGE_SIZE = 10;

    private final PostRepository postRepository;
    private final TagRepository tagRepository;


    public HomeService(PostRepository postRepository, TagRepository tagRepository) {
        this.postRepository = postRepository;
        this.tagRepository = tagRepository;
    }

    public List<String> getAllAuthors() {
        return postRepository.findAllAuthors();
    }
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    public Page<Post> getPosts(
            String keyword,
            List<String> authors,
            List<String> tags,
            LocalDate fromDate,
            LocalDate toDate,
            String sortOrder,
            int page) {

        Specification<Post> spec = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {

                String search = "%" + keyword.trim().toLowerCase() + "%";

                Join<Post, Tag> keywordTagJoin = root.join("tags", JoinType.LEFT);

                Predicate titleMatch = cb.like(
                        cb.lower(root.<String>get("title")), search);

                Predicate contentMatch = cb.like(
                        cb.lower(root.<String>get("content")), search);

                Predicate authorMatch = cb.like(
                        cb.lower(root.<String>get("author")), search);

                Predicate tagMatch = cb.like(
                        cb.lower(keywordTagJoin.<String>get("name")), search);

                predicates.add(cb.or(
                        titleMatch,
                        contentMatch,
                        authorMatch,
                        tagMatch
                ));

                query.distinct(true);
            }

            if (authors != null && !authors.isEmpty()) {
                predicates.add(root.get("author").in(authors));
            }

            if (tags != null && !tags.isEmpty()) {
                Join<Post, Tag> tagJoin = root.join("tags");
                predicates.add(tagJoin.get("name").in(tags));
                query.distinct(true);
            }

            if (fromDate != null) {
                Instant from = fromDate
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant();
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("published_at"), from));
            }

            if (toDate != null) {
                Instant toExclusive = toDate.plusDays(1)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant();
                predicates.add(
                        cb.lessThan(
                                root.get("published_at"), toExclusive));
            }

            if ("asc".equalsIgnoreCase(sortOrder)) {
                query.orderBy(cb.asc(root.get("published_at")));
            } else {
                query.orderBy(cb.desc(root.get("published_at")));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(page, PAGE_SIZE);

        return postRepository.findAll(spec, pageable);
    }
}
