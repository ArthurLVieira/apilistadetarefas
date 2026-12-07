package com.project.apilistadetarefas.mapper;

import com.project.apilistadetarefas.dto.request.TagRequest;
import com.project.apilistadetarefas.dto.response.TagResponse;
import com.project.apilistadetarefas.entity.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TagMapper {

    Tag toEntity(TagRequest request);

    TagResponse toDto(Tag tag);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(TagRequest request, @MappingTarget Tag tag);
}