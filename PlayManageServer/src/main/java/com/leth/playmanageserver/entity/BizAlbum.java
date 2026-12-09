package com.leth.playmanageserver.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BizAlbum {
    private Long id;
    private String name;
    private Long singerId;
    private String introduce;
    private String coverUrl;
    private LocalDate releaseDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer isDeleted;
}
