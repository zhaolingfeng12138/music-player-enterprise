package com.leth.playmanageserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BizMusic {
    private Long id;
    private String name;
    private Long singerId;
    private Long albumId;
    private String coverUrl;
    private String audioUrl;
    private String lyricText;
    private Integer durationSec;
    private Long playCount;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer isDeleted;
}
