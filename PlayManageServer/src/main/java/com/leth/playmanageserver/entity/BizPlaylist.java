package com.leth.playmanageserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BizPlaylist {
    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String coverUrl;
    private Integer isPublic;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer isDeleted;
}
