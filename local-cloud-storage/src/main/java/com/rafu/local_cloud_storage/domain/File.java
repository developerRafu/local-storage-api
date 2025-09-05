package com.rafu.local_cloud_storage.domain;

import com.rafu.local_cloud_storage.domain.enums.FileType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "files")
public class File {

    @Id
    private String id;
    private String path;
    private String name;
    private String extension;
    private LocalDateTime lastModified;
    private LocalDateTime created;
    private LocalDateTime linkExpirysIn;
    private FileType type;
    private String link;

    public boolean isLinkExpired() {
        return linkExpirysIn.isBefore(LocalDateTime.now());
    }
}
