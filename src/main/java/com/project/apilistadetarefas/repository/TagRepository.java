package com.project.apilistadetarefas.repository;

import com.project.apilistadetarefas.entity.Tag;
import com.project.apilistadetarefas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByIdAndUser(Long id, User user);

    List<Tag> findByUserOrderByNameAsc(User user);

    List<Tag> findByIdInAndUserOrderByNameAsc(Collection<Long> ids, User user);

    boolean existsByUserAndNameIgnoreCase(User user, String name);

    boolean existsByUserAndNameIgnoreCaseAndIdNot(User user, String name, Long id);

    boolean existsByUserAndColorIgnoreCase(User user, String color);

    boolean existsByUserAndColorIgnoreCaseAndIdNot(User user, String color, Long id);
}