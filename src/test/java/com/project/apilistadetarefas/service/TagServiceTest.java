package com.project.apilistadetarefas.service;

import com.project.apilistadetarefas.dto.request.TagRequest;
import com.project.apilistadetarefas.dto.response.TagResponse;
import com.project.apilistadetarefas.entity.Tag;
import com.project.apilistadetarefas.entity.User;
import com.project.apilistadetarefas.exception.enums.ErrorCode;
import com.project.apilistadetarefas.exception.exceptions.BusinessException;
import com.project.apilistadetarefas.mapper.TagMapper;
import com.project.apilistadetarefas.repository.TagRepository;
import com.project.apilistadetarefas.security.utils.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TagServiceTest {

    private TagRepository repository;
    private TagMapper mapper;
    private CurrentUser currentUser;
    private TagService service;
    private User user;

    @BeforeEach
    void setUp() {
        repository = mock(TagRepository.class);
        mapper = mock(TagMapper.class);
        currentUser = mock(CurrentUser.class);
        service = new TagService(repository, mapper, currentUser);
        user = User.builder().id(1L).build();
    }

    @Test
    void insertNormalizesNameAndAssociatesTagWithCurrentUser() {
        TagRequest request = TagRequest.builder().name(" Work ").color("#AABBCC").build();
        Tag tag = new Tag();
        TagResponse response = new TagResponse(3L, "Work", "#AABBCC");
        when(currentUser.getUser()).thenReturn(user);
        when(repository.existsByUserAndNameIgnoreCase(user, "Work")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(tag);
        when(repository.save(tag)).thenReturn(tag);
        when(mapper.toDto(tag)).thenReturn(response);

        assertSame(response, service.insert(request));

        assertEquals("Work", tag.getName());
        assertSame(user, tag.getUser());
        verify(repository).save(tag);
    }

    @Test
    void insertRejectsDuplicateNameForCurrentUser() {
        TagRequest request = TagRequest.builder().name("Work").build();
        when(currentUser.getUser()).thenReturn(user);
        when(repository.existsByUserAndNameIgnoreCase(user, "Work")).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> service.insert(request));

        assertEquals(ErrorCode.TAG_ALREADY_EXISTS.getCode(), exception.getCode());
    }

    @Test
    void insertRejectsColorAlreadyUsedByCurrentUser() {
        TagRequest request = TagRequest.builder().name("Personal").color(" #AABBCC ").build();
        when(currentUser.getUser()).thenReturn(user);
        when(repository.existsByUserAndNameIgnoreCase(user, "Personal")).thenReturn(false);
        when(repository.existsByUserAndColorIgnoreCase(user, "#AABBCC")).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> service.insert(request));

        assertEquals(ErrorCode.TAG_COLOR_ALREADY_EXISTS.getCode(), exception.getCode());
    }

    @Test
    void updateRejectsColorAlreadyUsedByAnotherTagOfCurrentUser() {
        Tag tag = Tag.builder().id(1L).name("Work").color("#000000").user(user).build();
        TagRequest request = TagRequest.builder().name("Work").color("#AABBCC").build();
        when(currentUser.getUser()).thenReturn(user);
        when(repository.findByIdAndUser(1L, user)).thenReturn(Optional.of(tag));
        when(repository.existsByUserAndColorIgnoreCaseAndIdNot(user, "#AABBCC", 1L)).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> service.update(1L, request));

        assertEquals(ErrorCode.TAG_COLOR_ALREADY_EXISTS.getCode(), exception.getCode());
    }

    @Test
    void findByIdDoesNotExposeTagOwnedByAnotherUser() {
        when(currentUser.getUser()).thenReturn(user);
        when(repository.findByIdAndUser(9L, user)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> service.findById(9L));

        assertEquals(ErrorCode.TAG_NOT_FOUND.getCode(), exception.getCode());
    }
}