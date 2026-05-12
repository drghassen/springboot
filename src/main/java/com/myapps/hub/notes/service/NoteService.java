package com.myapps.hub.notes.service;

import com.myapps.hub.notes.dto.NoteHistoryResponse;
import com.myapps.hub.notes.dto.NoteRequest;
import com.myapps.hub.notes.dto.NoteResponse;
import com.myapps.hub.notes.entity.Note.NoteTag;
import com.myapps.hub.notes.entity.NoteHistory;
import com.myapps.hub.notes.entity.Note;
import com.myapps.hub.notes.mapper.NoteMapper;
import com.myapps.hub.notes.repository.NoteHistoryRepository;
import com.myapps.hub.notes.repository.NoteRepository;
import com.myapps.hub.shared.exception.ResourceNotFoundException;
import com.myapps.hub.user.entity.User;
import com.myapps.hub.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final NoteHistoryRepository noteHistoryRepository;
    private final UserService userService;
    private final NoteMapper noteMapper;

    @Transactional(readOnly = true)
    public Page<NoteResponse> findAllForUser(Long userId, String query, Set<NoteTag> tags, Boolean favorite, Boolean archived, Pageable pageable) {
        userService.getUserOrThrow(userId);
        return noteRepository.findAll(noteFilters(userId, query, tags, favorite, archived), pageable).map(noteMapper::toDto);
    }

    @Transactional(readOnly = true)
    public NoteResponse findByIdForUser(Long userId, Long id) {
        return noteMapper.toDto(getNoteOrThrow(userId, id));
    }

    @Transactional
    public NoteResponse create(Long userId, NoteRequest request) {
        return noteRepository.findFirstByUserIdAndTitleIgnoreCaseAndContent(userId, request.title(), request.content())
                .map(noteMapper::toDto)
                .orElseGet(() -> {
                    User user = userService.getUserOrThrow(userId);
                    Note note = noteMapper.toEntity(request);
                    note.setUser(user);
                    applyOptionalState(request, note);
                    return noteMapper.toDto(noteRepository.save(note));
                });
    }

    @Transactional
    public NoteResponse update(Long userId, Long id, NoteRequest request) {
        Note note = getNoteOrThrow(userId, id);
        saveHistory(note, "UPDATED");
        noteMapper.updateEntity(request, note);
        applyOptionalState(request, note);
        return noteMapper.toDto(note);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Note note = getNoteOrThrow(userId, id);
        saveHistory(note, "DELETED");
        noteRepository.delete(note);
    }

    @Transactional
    public NoteResponse setFavorite(Long userId, Long id, boolean enabled) {
        Note note = getNoteOrThrow(userId, id);
        saveHistory(note, enabled ? "FAVORITED" : "UNFAVORITED");
        note.setFavorite(enabled);
        return noteMapper.toDto(note);
    }

    @Transactional
    public NoteResponse setArchived(Long userId, Long id, boolean enabled) {
        Note note = getNoteOrThrow(userId, id);
        saveHistory(note, enabled ? "ARCHIVED" : "UNARCHIVED");
        note.setArchived(enabled);
        return noteMapper.toDto(note);
    }

    @Transactional(readOnly = true)
    public List<NoteHistoryResponse> findHistory(Long userId, Long id) {
        getNoteOrThrow(userId, id);
        return noteHistoryRepository.findByNoteIdAndUserIdOrderByChangedAtDesc(id, userId).stream()
                .map(history -> new NoteHistoryResponse(
                        history.getId(),
                        history.getNoteId(),
                        history.getUser().getId(),
                        history.getAction(),
                        history.getTitle(),
                        history.getContent(),
                        history.getTags(),
                        history.isFavorite(),
                        history.isArchived(),
                        history.getChangedAt()
                ))
                .toList();
    }

    private Note getNoteOrThrow(Long userId, Long id) {
        return noteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found with id: " + id));
    }

    private Specification<Note> noteFilters(Long userId, String query, Set<NoteTag> tags, Boolean favorite, Boolean archived) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            var predicate = criteriaBuilder.equal(root.get("user").get("id"), userId);
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.toLowerCase(Locale.ROOT).trim() + "%";
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.or(
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                                criteriaBuilder.like(criteriaBuilder.lower(root.get("content")), pattern)
                        )
                );
            }
            if (tags != null && !tags.isEmpty()) {
                var tagsJoin = root.join("tags");
                predicate = criteriaBuilder.and(predicate, tagsJoin.in(tags));
                criteriaQuery.distinct(true);
            }
            if (favorite != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("favorite"), favorite));
            }
            if (archived != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("archived"), archived));
            }
            return predicate;
        };
    }

    private void applyOptionalState(NoteRequest request, Note note) {
        if (request.tags() != null) {
            note.setTags(request.tags());
        }
        if (request.favorite() != null) {
            note.setFavorite(request.favorite());
        }
        if (request.archived() != null) {
            note.setArchived(request.archived());
        }
    }

    private void saveHistory(Note note, String action) {
        NoteHistory history = new NoteHistory();
        history.setNoteId(note.getId());
        history.setUser(note.getUser());
        history.setAction(action);
        history.setTitle(note.getTitle());
        history.setContent(note.getContent());
        history.setTags(note.getTags().stream().map(Enum::name).collect(Collectors.joining(",")));
        history.setFavorite(note.isFavorite());
        history.setArchived(note.isArchived());
        history.setChangedAt(Instant.now());
        noteHistoryRepository.save(history);
    }
}
