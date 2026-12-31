package com.bookworm.store.repository;

import com.bookworm.store.entity.Author;
import com.bookworm.store.entity.FollowedAuthor;
import com.bookworm.store.entity.FollowedAuthorId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FollowedAuthorRepository extends JpaRepository<FollowedAuthor, FollowedAuthorId> {

    @Query("select f.author from FollowedAuthor f where f.id.userId = :userId order by f.followedAt desc, f.id.authorId desc")
    List<Author> findAuthorsByUserId(@Param("userId") Long userId);
}