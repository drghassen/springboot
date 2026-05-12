package com.myapps.hub.notes.repository;

import com.myapps.hub.notes.entity.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long>, JpaSpecificationExecutor<Note> {

    Page<Note> findByUserId(Long userId, Pageable pageable);

    long countByUserId(Long userId);

    List<Note> findTop5ByUserIdAndArchivedFalseOrderByUpdatedAtDesc(Long userId);

    Optional<Note> findByIdAndUserId(Long id, Long userId);

    Optional<Note> findFirstByUserIdAndTitleIgnoreCaseAndContent(Long userId, String title, String content);
}
