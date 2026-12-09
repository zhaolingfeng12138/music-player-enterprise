package com.leth.playmanageserver.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

@Data
public class MusicCreateRequest {
    @NotBlank(message = "歌曲名称不能为空")
    private String name;

    @NotNull(message = "歌手ID不能为空")
    @Positive(message = "歌手ID必须为正数")
    private Long singerId;

    private Long albumId;
    private String coverUrl;

    @NotBlank(message = "音频地址不能为空")
    private String audioUrl;

    private String lyricText;
    private Integer durationSec = 0;
}
