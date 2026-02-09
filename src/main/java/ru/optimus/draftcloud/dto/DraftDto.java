package ru.optimus.draftcloud.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;


/**
 * DTO for {@link ru.optimus.draftcloud.model.Draft}
 */
@Builder
public record DraftDto(Long id, @Size(min = 1, max = 512) String key, @Size(min = 0, max = 4096) String draftDescription) {


}