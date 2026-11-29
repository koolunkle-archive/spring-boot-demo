package com.example.demo.post.repository;

import com.example.demo.global.config.JpaAuditingConfig;
import com.example.demo.post.entity.Post;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaAuditingConfig.class)
class PostRepositoryTest {

    @Autowired
    PostRepository postRepository;

    @Test
    @DisplayName("existsByTitle: 같은 제목이 있으면 true")
    void existsByTitle() {
        postRepository.save(Post.builder().title("제목").content("내용").build());

        assertThat(postRepository.existsByTitle("제목")).isTrue();
        assertThat(postRepository.existsByTitle("다른 제목")).isFalse();
    }

    @Test
    @DisplayName("저장하면 createdAt이 자동으로 채워진다")
    void auditing() {
        Post saved = postRepository.save(Post.builder().title("제목").content("내용").build());

        assertThat(saved.getCreatedAt()).isNotNull();
    }
}
