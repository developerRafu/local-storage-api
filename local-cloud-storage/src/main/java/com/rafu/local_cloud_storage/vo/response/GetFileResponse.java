package com.rafu.local_cloud_storage.vo.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetFileResponse {
    private String id;
    private String name;
    private String path;
    private String link;
    private LocalDateTime lastModified;
    private LocalDateTime created;
}
