package com.rafu.local_cloud_storage.service;

import com.rafu.local_cloud_storage.domain.File;
import com.rafu.local_cloud_storage.domain.enums.FileType;
import com.rafu.local_cloud_storage.repository.FileRepository;
import com.rafu.local_cloud_storage.util.ReflectionFilterUtil;
import com.rafu.local_cloud_storage.vo.request.GetFileRequest;
import com.rafu.local_cloud_storage.vo.response.GetFileResponse;
import com.rafu.local_cloud_storage.vo.response.PostFileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class FileService {
    private final FileRepository fileRepository;
    private final MinioService minioService;

    public PostFileResponse save(final MultipartFile file) {
        final LocalDateTime created = LocalDateTime.now();
        final String id = UUID.randomUUID().toString();
        final String path = getFormat(created, file, id);

        final var link = minioService.uploadFile(path, file);

        final var fileDb = fileRepository.save(File.builder()
                .id(id)
                .name(file.getOriginalFilename())
                .extension(getFileExtension(file.getOriginalFilename()))
                .created(created)
                .lastModified(created)
                .type(determineFileType(file.getContentType()))
                .path(path)
                .link(link)
                .linkExpirysIn(created.plusDays(1L))
                .build());

        return PostFileResponse.builder()
                .id(fileDb.getId())
                .name(fileDb.getName())
                .path(fileDb.getPath())
                .link(link)
                .build();
    }

    public Page<GetFileResponse> getFiles(GetFileRequest request) {
        File probe = new File();

        Example<File> example = ReflectionFilterUtil.hasFilters(request) ? ReflectionFilterUtil.buildExampleFromFilters(probe, request) : Example.of(probe);

        Sort sort = getSort(request);

        Pageable pageable = getPageable(request, sort);

        Page<File> filesPage = fileRepository.findAll(example, pageable);

        validateLinks(filesPage);

        return filesPage
                .map(this::convertToResponse);
    }

    private void validateLinks(Page<File> filesPage) {
        filesPage.stream().parallel().forEach(file -> {
            if (file.isLinkExpired()) {
                file.setLink(minioService.getObjectUrl(file.getPath()));
                file.setLinkExpirysIn(LocalDateTime.now().plusDays(1L));
                fileRepository.save(file);
            }
        });
    }

    private GetFileResponse convertToResponse(File file) {
        return GetFileResponse.builder()
                .id(file.getId())
                .name(file.getName())
                .path(file.getPath())
                .link(file.getLink())
                .lastModified(file.getLastModified())
                .created(file.getCreated())
                .build();
    }

    private PageRequest getPageable(GetFileRequest request, Sort sort) {
        return PageRequest.of(
                request.getPage(),
                request.getPageSize() > 0 ? request.getPageSize() : 10,
                sort
        );
    }

    private Sort getSort(GetFileRequest request) {
        return Sort.by(
                request.getOrderBy() != null ? request.getOrderBy() : Sort.Direction.ASC,
                request.getOrderField() != null ? request.getOrderField() : "created"
        );
    }

    private String getFormat(LocalDateTime created, MultipartFile file, String id) {
        return String.format("%s/%s/%s/%s-%s", created.getYear(), created.getMonthValue(), created.getDayOfMonth(), id, file.getOriginalFilename());
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    private FileType determineFileType(String contentType) {
        if (contentType == null) {
            return FileType.OTHER;
        }

        List<Map.Entry<Predicate<String>, FileType>> typeRules = List.of(
                Map.entry(pattern -> pattern.startsWith("image/"), FileType.IMAGE),
                Map.entry(pattern -> pattern.startsWith("video/"), FileType.VIDEO),
                Map.entry(pattern -> pattern.equals("application/pdf"), FileType.DOCUMENT),
                Map.entry(pattern -> pattern.startsWith("text/"), FileType.DOCUMENT),
                Map.entry(pattern -> pattern.equals("application/msword"), FileType.DOCUMENT),
                Map.entry(pattern -> pattern.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document"), FileType.DOCUMENT)
        );

        return typeRules.stream()
                .filter(entry -> entry.getKey().test(contentType))
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(FileType.OTHER);
    }
}
