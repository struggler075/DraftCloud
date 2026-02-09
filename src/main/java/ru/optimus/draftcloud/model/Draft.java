package ru.optimus.draftcloud.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@Table(name = "app_draft", indexes = {
        @Index(name = "idx_app_draft_key", columnList = "`key`"),
        @Index(name = "idx_app_draft_created_at", columnList = "created_at")
})
public class Draft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 512, unique = true, name = "`key`")
    @Size(min = 1, max = 512)
    private String key;

    @Size(max = 4096)
    @Column(length = 4096, columnDefinition = "TEXT", name = "draft_description")
    private String draftDescription;

    @Column(name = "created_at")
    private Instant createdAt;

    @PostPersist
    public void postPersist() {
        createdAt = Instant.now().atZone(ZoneId.of("Europe/Moscow")).toInstant();
    }
}