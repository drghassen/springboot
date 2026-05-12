package com.myapps.hub.notes.entity;

import com.myapps.hub.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "note_history")
public class NoteHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "note_history_seq")
    @SequenceGenerator(name = "note_history_seq", sequenceName = "note_history_seq", initialValue = 100, allocationSize = 1)
    private Long id;

    @Column(name = "note_id", nullable = false)
    private Long noteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 30)
    private String action;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 5000)
    private String content;

    @Column(length = 500)
    private String tags;

    @Column(nullable = false)
    private boolean favorite;

    @Column(nullable = false)
    private boolean archived;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;
}
