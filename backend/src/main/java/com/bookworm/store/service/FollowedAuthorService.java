package com.bookworm.store.service;

import com.bookworm.store.dto.AuthorDto;
import com.bookworm.store.entity.Author;
import com.bookworm.store.entity.FollowedAuthor;
import com.bookworm.store.entity.FollowedAuthorId;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.BookMapper;
import com.bookworm.store.repository.AuthorRepository;
import com.bookworm.store.repository.FollowedAuthorRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FollowedAuthorService {

    private final FollowedAuthorRepository followedRepository;
    private final AuthorRepository authorRepository;
    private final BookMapper bookMapper;
    private final Clock clock;

    public FollowedAuthorService(FollowedAuthorRepository followedRepository, AuthorRepository authorRepository,
            BookMapper bookMapper, Clock clock) {
        this.followedRepository = followedRepository;
        this.authorRepository = authorRepository;
        this.bookMapper = bookMapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<AuthorDto> list(Long userId) {
        return followedRepository.findAuthorsByUserId(userId).stream().map(bookMapper::toAuthor).toList();
    }

    /** Idempotent: following an author that is already followed returns the author unchanged. */
    public AuthorDto follow(Long userId, Long authorId) {
        Author author = authorRepository.findById(authorId).orElseThrow(() -> new NotFoundException("Author not found"));
        if (!followedRepository.existsById(new FollowedAuthorId(userId, authorId))) {
            followedRepository.save(new FollowedAuthor(userId, authorId, clock.instant()));
        }
        return bookMapper.toAuthor(author);
    }

    public void unfollow(Long userId, Long authorId) {
        FollowedAuthorId id = new FollowedAuthorId(userId, authorId);
        if (!followedRepository.existsById(id)) {
            throw new NotFoundException("Author is not followed");
        }
        followedRepository.deleteById(id);
    }
}