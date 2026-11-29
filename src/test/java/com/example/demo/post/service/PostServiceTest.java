package com.example.demo.post.service;

import com.example.demo.global.error.BusinessException;
import com.example.demo.global.error.ErrorCode;
import com.example.demo.post.dto.PostCreateRequest;
import com.example.demo.post.dto.PostResponse;
import com.example.demo.post.entity.Post;
import com.example.demo.post.repository.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    PostRepository postRepository;

    @InjectMocks
    PostService postService;

    @Test
    @DisplayName("게시글 생성 성공")
    void create_success() {
        // given
        PostCreateRequest request = new PostCreateRequest("제목", "내용");
        Post saved = request.toEntity();
        ReflectionTestUtils.setField(saved, "id", 1L); // DB가 채워 줄 id를 흉내
        given(postRepository.existsByTitle("제목")).willReturn(false);
        given(postRepository.save(any(Post.class))).willReturn(saved);

        // when
        PostResponse response = postService.create(request);

        // then
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("제목");
    }

    @Test
    @DisplayName("중복 제목이면 예외가 발생하고 저장하지 않는다")
    void create_duplicateTitle() {
        given(postRepository.existsByTitle("제목")).willReturn(true);

        assertThatThrownBy(() -> postService.create(new PostCreateRequest("제목", "내용")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DUPLICATE_POST_TITLE);

        then(postRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("없는 게시글을 조회하면 POST_NOT_FOUND 예외가 발생한다")
    void getPost_notFound() {
        given(postRepository.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> postService.getPost(999L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.POST_NOT_FOUND);
    }
}
