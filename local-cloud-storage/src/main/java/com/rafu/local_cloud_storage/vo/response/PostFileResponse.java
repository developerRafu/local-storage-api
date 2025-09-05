package com.rafu.local_cloud_storage.vo.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PostFileResponse {
    private String id;
    private String path;
    private String name;
    private String link;
}
