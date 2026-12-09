package com.leth.playmanageserver.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MusicVO {
    private Long id;
    private String name;
    private Long singerId;
    private String singerName;
    private Long albumId;
    private String albumName;
    private String coverUrl;
    private String audioUrl;
    private String lyricText;
    private Integer durationSec;
    private Long playCount;
    private Integer status;
    private LocalDateTime createdAt;
}
