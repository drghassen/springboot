package com.myapps.hub.notes.repository;

import com.myapps.hub.notes.entity.NoteHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteHistoryRepository extends JpaRepository<NoteHistory, Long> {

    List<NoteHistory> findByNoteIdAndUserIdOrderByChangedAtDesc(Long noteId, Long userId);
}
