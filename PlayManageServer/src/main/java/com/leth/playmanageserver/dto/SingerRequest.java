package com.leth.playmanageserver.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class SingerRequest {
    @NotBlank(message = "歌手名称不能为空")
    private String name;
    private String introduce = "";
    private String avatarUrl = "";
    private String region = "华语";
}
