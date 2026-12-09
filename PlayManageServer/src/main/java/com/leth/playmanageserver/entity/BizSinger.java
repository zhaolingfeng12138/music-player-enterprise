package com.leth.playmanageserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BizSinger {
    private Long id;
    private String name;
    private String introduce;
    private String avatarUrl;
    private String region;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer isDeleted;
}
