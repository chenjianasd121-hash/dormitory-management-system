package com.university.dormitory.module.file.controller;

import com.university.dormitory.common.api.*;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.security.TraceContext;
import com.university.dormitory.module.file.dto.FileQuery;
import com.university.dormitory.module.file.service.FileService;
import com.university.dormitory.module.file.vo.FileMetadataVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/files")
@Validated
@Tag(name = "文件")
public class FileController {
    private final FileService service;
    private final TraceContext trace;
    public FileController(FileService service, TraceContext trace) { this.service = service; this.trace = trace; }

    @GetMapping
    @PreAuthorize("@permissionChecker.has('file:content:view')")
    public ApiResponse<PageResponse<FileMetadataVO>> page(@Valid FileQuery query,
                                                          @AuthenticationPrincipal DormitoryPrincipal principal) {
        return ApiResponse.success(service.page(query, principal), trace.traceId());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@permissionChecker.has('file:upload')")
    public ApiResponse<IdVO> upload(@RequestPart("file") MultipartFile file,
                                    @AuthenticationPrincipal DormitoryPrincipal principal,
                                    HttpServletRequest request) {
        return ApiResponse.success(service.upload(file, principal, request), trace.traceId());
    }

    @GetMapping("/{id}/content")
    @PreAuthorize("@permissionChecker.has('file:content:view')")
    public ResponseEntity<InputStreamResource> content(@PathVariable @Positive Long id,
                                                       @RequestParam(defaultValue = "false") boolean download,
                                                       @AuthenticationPrincipal DormitoryPrincipal principal,
                                                       HttpServletRequest request) {
        return service.content(id, download, principal, request);
    }
}
