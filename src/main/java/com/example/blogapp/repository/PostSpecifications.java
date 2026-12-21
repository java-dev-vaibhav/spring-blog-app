package com.example.blogapp.repository;

import com.example.blogapp.model.Post;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PostSpecifications {

    public static Specification<Post> withFilters(String search,
                                                  List<Long> authorIds,
                                                  List<Long> tagIds,
                                                  LocalDate fromDate,
                                                  LocalDate toDate) {
        return (root, query, cb) -> {
            query.distinct(true); // joins on tags can duplicate rows
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.isTrue(root.get("published")));

            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                Join<Object, Object> author = root.join("author", JoinType.LEFT);
                Join<Object, Object> tag = root.join("tags", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), like),
                        cb.like(cb.lower(root.<String>get("content")), like),
                        cb.like(cb.lower(root.<String>get("excerpt")), like),
                        cb.like(cb.lower(author.<String>get("name")), like),
                        cb.like(cb.lower(tag.<String>get("name")), like)
                ));
            }

            if (authorIds != null && !authorIds.isEmpty()) {
                predicates.add(root.get("author").get("id").in(authorIds));
            }

            if (tagIds != null && !tagIds.isEmpty()) {
                Join<Object, Object> filterTag = root.join("tags", JoinType.INNER);
                predicates.add(filterTag.get("id").in(tagIds));
            }

            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.<java.time.LocalDateTime>get("publishedAt"), fromDate.atStartOfDay()));
            }
            if (toDate != null) {
                predicates.add(cb.lessThan(
                        root.<java.time.LocalDateTime>get("publishedAt"), toDate.plusDays(1).atStartOfDay()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}