package com.myapps.hub.notes.controller;

import com.myapps.hub.notes.dto.NoteHistoryResponse;
import com.myapps.hub.notes.dto.NoteRequest;
import com.myapps.hub.notes.dto.NoteResponse;
import com.myapps.hub.notes.dto.NoteStateRequest;
import com.myapps.hub.notes.entity.Note.NoteTag;
import com.myapps.hub.notes.service.NoteService;
import com.myapps.hub.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    public ApiResponse<Page<NoteResponse>> findAll(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Set<NoteTag> tags,
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(required = false) Boolean archived,
            Pageable pageable
    ) {
        return ApiResponse.success(noteService.findAllForUser(userId, q, tags, favorite, archived, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<NoteResponse> findById(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return ApiResponse.success(noteService.findByIdForUser(userId, id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<NoteResponse>> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody NoteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Note created or returned if already existing", noteService.create(userId, request)));
    }

    @PutMapping("/{id}")
    public ApiResponse<NoteResponse> update(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request
    ) {
        return ApiResponse.success("Note updated", noteService.update(userId, id, request));
    }

    @PatchMapping("/{id}/favorite")
    public ApiResponse<NoteResponse> setFavorite(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody NoteStateRequest request
    ) {
        return ApiResponse.success("Note favorite state updated", noteService.setFavorite(userId, id, request.enabled()));
    }

    @PatchMapping("/{id}/archive")
    public ApiResponse<NoteResponse> setArchived(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody NoteStateRequest request
    ) {
        return ApiResponse.success("Note archive state updated", noteService.setArchived(userId, id, request.enabled()));
    }

    @GetMapping("/{id}/history")
    public ApiResponse<List<NoteHistoryResponse>> findHistory(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return ApiResponse.success(noteService.findHistory(userId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        noteService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }
}
