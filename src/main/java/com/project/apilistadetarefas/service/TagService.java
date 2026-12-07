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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TagService {

    private final TagRepository repository;
    private final TagMapper mapper;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<TagResponse> findAll() {
        return repository.findByUserOrderByNameAsc(currentUser.getUser())
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TagResponse findById(Long id) {
        return mapper.toDto(getOwnerOrThrow(id));
    }

    public TagResponse insert(TagRequest request) {
        User user = currentUser.getUser();
        String normalizedName = request.getName().trim();
        if (repository.existsByUserAndNameIgnoreCase(user, normalizedName)) {
            throw new BusinessException(ErrorCode.TAG_ALREADY_EXISTS);
        }

        String normalizedColor = trimToNull(request.getColor());
        if (normalizedColor != null && repository.existsByUserAndColorIgnoreCase(user, normalizedColor)) {
            throw new BusinessException(ErrorCode.TAG_COLOR_ALREADY_EXISTS);
        }

        Tag tag = mapper.toEntity(request);
        tag.setName(normalizedName);
        tag.setColor(normalizedColor);
        tag.setUser(user);

        return mapper.toDto(repository.save(tag));
    }

    public TagResponse update(Long id, TagRequest request) {
        Tag tag = getOwnerOrThrow(id);
        String normalizedName = request.getName().trim();
        if (!tag.getName().equalsIgnoreCase(normalizedName)
                && repository.existsByUserAndNameIgnoreCaseAndIdNot(currentUser.getUser(), normalizedName, id)) {
            throw new BusinessException(ErrorCode.TAG_ALREADY_EXISTS);
        }

        String normalizedColor = trimToNull(request.getColor());
        if (normalizedColor != null
                && repository.existsByUserAndColorIgnoreCaseAndIdNot(currentUser.getUser(), normalizedColor, id)) {
            throw new BusinessException(ErrorCode.TAG_COLOR_ALREADY_EXISTS);
        }

        mapper.updateEntity(request, tag);
        tag.setName(normalizedName);
        tag.setColor(normalizedColor);
        return mapper.toDto(repository.save(tag));
    }

    public void deleteById(Long id) {
        repository.delete(getOwnerOrThrow(id));
    }

    private Tag getOwnerOrThrow(Long id) {
        return repository.findByIdAndUser(id, currentUser.getUser())
                .orElseThrow(() -> new BusinessException(ErrorCode.TAG_NOT_FOUND));
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}