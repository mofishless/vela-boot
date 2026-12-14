package io.github.mofishless.vela.data;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public abstract class BaseEntity {

    private Long createdBy;

    private Long updatedBy;

    private String createdOrgNo;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
