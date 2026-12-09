package com.leth.playmanageserver.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDate;

@Data
public class AlbumRequest {
    @NotBlank(message = "专辑名称不能为空")
    private String name;

    @NotNull(message = "歌手ID不能为空")
    @Positive(message = "歌手ID必须为正数")
    private Long singerId;

    private String introduce = "";
    private String coverUrl = "";
    private LocalDate releaseDate;
}
