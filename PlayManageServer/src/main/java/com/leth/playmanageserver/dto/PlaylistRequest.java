package com.leth.playmanageserver.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class PlaylistRequest {
    @NotBlank(message = "歌单标题不能为空")
    private String title;
    private String description = "";
    private String coverUrl = "";
    private Integer isPublic = 1;
}
