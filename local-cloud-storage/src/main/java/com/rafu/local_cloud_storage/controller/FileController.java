package com.rafu.local_cloud_storage.controller;

import com.rafu.local_cloud_storage.service.FileService;
import com.rafu.local_cloud_storage.vo.request.GetFileRequest;
import com.rafu.local_cloud_storage.vo.response.GetFileResponse;
import com.rafu.local_cloud_storage.vo.response.PostFileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RequestMapping("/v1/files")
@RestController
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;

    @PostMapping
    public ResponseEntity<PostFileResponse> postFile(
            @RequestParam MultipartFile file
    ) {
        return ResponseEntity.ok(fileService.save(file));
    }

    @GetMapping
    public ResponseEntity<Page<GetFileResponse>> getFile(
            @RequestParam final Integer page,
            @RequestParam final Integer size
    ) {
        return ResponseEntity.ok(fileService.getFiles(GetFileRequest.builder().page(page).pageSize(size).build()));
    }
}
