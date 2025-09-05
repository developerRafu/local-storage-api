package com.rafu.local_cloud_storage.vo.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.domain.Sort;
@Builder
@Data
public class GetFileRequest {
    private String id;
    private String name;
    private String type;

    @NotNull(message = "Page is required")
    @Min(value = 0, message = "Page must be greater than or equal to 0")
    private Integer page = 0;

    @NotNull(message = "Page size is required")
    @Min(value = 1, message = "Page size must be greater than or equal to 1")
    @Max(value = 100, message = "Page size must be less than or equal to 100")
    private Integer pageSize = 10;

    private Sort.Direction orderBy = Sort.Direction.ASC;
    private String orderField = "created";
}