package com.example.demo.post.controller;

import com.example.demo.global.error.BusinessException;
import com.example.demo.global.error.ErrorCode;
import com.example.demo.post.dto.PostResponse;
import com.example.demo.post.service.PostService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PostController.class)
class PostControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    PostService postService;

    @Test
    @DisplayName("생성 성공: 201 + Location 헤더")
    void create_success() throws Exception {
        given(postService.create(any()))
                .willReturn(new PostResponse(1L, "제목", "내용", null, null));

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "title": "제목", "content": "내용" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/posts/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("빈 제목: 400 + 필드 에러, Service는 호출되지 않음")
    void create_blankTitle() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "title": "", "content": "내용" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("C001"))
                .andExpect(jsonPath("$.errors[0].field").value("title"));

        verifyNoInteractions(postService);
    }

    @Test
    @DisplayName("없는 게시글: 404 + P001")
    void getPost_notFound() throws Exception {
        given(postService.getPost(999L))
                .willThrow(new BusinessException(ErrorCode.POST_NOT_FOUND));

        mockMvc.perform(get("/api/posts/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("P001"));
    }

    @Test
    @DisplayName("수정할 때 음수 id + 빈 제목: 400 + 에러 2개")
    void update_invalidIdAndTitle() throws Exception {
        mockMvc.perform(put("/api/posts/-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "title": "", "content": "내용" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("C001"))
                .andExpect(jsonPath("$.errors", hasSize(2)));
    }
}
