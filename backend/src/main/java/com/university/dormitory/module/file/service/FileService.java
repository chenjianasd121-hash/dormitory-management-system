package com.university.dormitory.module.file.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.common.api.IdVO;
import com.university.dormitory.common.api.PageResponse;
import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.config.AppProperties;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.file.dto.FileQuery;
import com.university.dormitory.module.file.entity.FileMetadataEntity;
import com.university.dormitory.module.file.mapper.FileMetadataMapper;
import com.university.dormitory.module.file.vo.FileMetadataVO;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {
    private final FileMetadataMapper mapper;
    private final AuditService audit;
    private final BusinessTime time;
    private final Path root;
    private final long maxBytes;

    public FileService(FileMetadataMapper mapper, AuditService audit, BusinessTime time, AppProperties properties) {
        this.mapper = mapper;
        this.audit = audit;
        this.time = time;
        this.root = Path.of(properties.file().storagePath()).toAbsolutePath().normalize();
        this.maxBytes = properties.file().maxFileBytes();
    }

    @PostConstruct
    void initialize() throws IOException {
        Files.createDirectories(root);
        if (!Files.isDirectory(root) || !Files.isWritable(root)) throw new IOException("DMS_FILE_STORAGE_PATH不可写");
    }

    @Transactional(rollbackFor = Exception.class)
    public IdVO upload(MultipartFile part, DormitoryPrincipal principal, HttpServletRequest request) {
        if (part == null || part.isEmpty()) throw new BusinessException(ErrorCode.COMMON_40001, "文件不能为空");
        if (part.getSize() > maxBytes) throw new BusinessException(ErrorCode.FILE_41301);
        String declared = normalizeMime(part.getContentType());
        Path target = null;
        try {
            byte[] header;
            try (InputStream input = part.getInputStream()) { header = input.readNBytes(16); }
            String detected = detectMime(header);
            if (!Objects.equals(declared, detected)) throw new BusinessException(ErrorCode.FILE_41501);
            String storedName = UUID.randomUUID().toString().replace("-", "") + extension(detected);
            LocalDate date = time.localNow().toLocalDate();
            Path directory = checked(root.resolve(String.valueOf(date.getYear()))
                    .resolve(String.format("%02d", date.getMonthValue())));
            Files.createDirectories(directory);
            target = checked(directory.resolve(storedName));
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            long copied = copy(part, target, digest);
            FileMetadataEntity entity = new FileMetadataEntity();
            entity.setOwnerUserId(principal.userId());
            entity.setOriginalName(safeName(part.getOriginalFilename()));
            entity.setStoredName(storedName);
            entity.setRelativePath(root.relativize(target).toString().replace('\\', '/'));
            entity.setMimeType(detected);
            entity.setSizeBytes(copied);
            entity.setSha256(HexFormat.of().formatHex(digest.digest()));
            entity.setStatus("ACTIVE");
            if (mapper.insert(entity) != 1) throw new IllegalStateException("file metadata insert failed");
            audit.record(principal, "FILE_UPLOADED", "FILE", String.valueOf(entity.getId()), "SUCCESS", "上传业务附件", request);
            return IdVO.of(entity.getId());
        } catch (BusinessException exception) {
            deleteQuietly(target);
            throw exception;
        } catch (IOException | NoSuchAlgorithmException exception) {
            deleteQuietly(target);
            throw new IllegalStateException("文件存储失败", exception);
        }
    }

    private long copy(MultipartFile part, Path target, MessageDigest digest) throws IOException {
        long copied = 0;
        try (InputStream input = part.getInputStream();
             OutputStream output = Files.newOutputStream(target, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) >= 0) {
                copied += count;
                if (copied > maxBytes) throw new BusinessException(ErrorCode.FILE_41301);
                digest.update(buffer, 0, count);
                output.write(buffer, 0, count);
            }
        }
        return copied;
    }

    @Transactional(readOnly = true)
    public PageResponse<FileMetadataVO> page(FileQuery query, DormitoryPrincipal principal) {
        Page<FileMetadataEntity> page = new Page<>(query.getPage(), query.getSize());
        IPage<FileMetadataEntity> result = mapper.pageVisible(page, principal.userId(), principal.hasRole("ADMIN"));
        return PageResponse.from(result, result.getRecords().stream().map(this::toVO).toList());
    }

    public ResponseEntity<InputStreamResource> content(Long id, boolean download, DormitoryPrincipal principal,
                                                        HttpServletRequest request) {
        FileMetadataEntity entity = requireActive(id);
        assertVisible(entity, principal);
        Path path = checked(root.resolve(entity.getRelativePath()));
        if (!Files.isRegularFile(path)) throw new BusinessException(ErrorCode.FILE_40401);
        try {
            InputStreamResource resource = new InputStreamResource(Files.newInputStream(path, StandardOpenOption.READ));
            ContentDisposition disposition = (download ? ContentDisposition.attachment() : ContentDisposition.inline())
                    .filename(entity.getOriginalName(), java.nio.charset.StandardCharsets.UTF_8).build();
            audit.record(principal, "FILE_CONTENT_ACCESSED", "FILE", String.valueOf(id), "SUCCESS", "访问业务附件", request);
            return ResponseEntity.ok().contentType(MediaType.parseMediaType(entity.getMimeType()))
                    .contentLength(entity.getSizeBytes()).header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                    .header("X-Content-Type-Options", "nosniff").body(resource);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.FILE_40401);
        }
    }

    public void attachToRepair(List<Long> fileIds, Long repairId, DormitoryPrincipal principal) {
        if (fileIds == null || fileIds.isEmpty()) return;
        for (Long fileId : fileIds) {
            FileMetadataEntity entity = requireActive(fileId);
            if (!Objects.equals(entity.getOwnerUserId(), principal.userId()) || entity.getResourceType() != null)
                throw new BusinessException(ErrorCode.FILE_40301);
            if (mapper.attach(fileId, "REPAIR_ORDER", repairId) != 1)
                throw new BusinessException(ErrorCode.COMMON_40901);
        }
    }

    private void assertVisible(FileMetadataEntity entity, DormitoryPrincipal principal) {
        if (principal.hasRole("ADMIN") || Objects.equals(entity.getOwnerUserId(), principal.userId())) return;
        if (principal.hasRole("DORM_MANAGER") && !principal.buildingIds().isEmpty()
                && mapper.canManagerAccessRepair(entity.getId(), List.copyOf(principal.buildingIds()))) return;
        throw new BusinessException(ErrorCode.FILE_40301);
    }

    private FileMetadataEntity requireActive(Long id) {
        FileMetadataEntity entity = mapper.selectById(id);
        if (entity == null || !"ACTIVE".equals(entity.getStatus())) throw new BusinessException(ErrorCode.FILE_40401);
        return entity;
    }

    Path checked(Path candidate) {
        Path normalized = candidate.toAbsolutePath().normalize();
        if (!normalized.startsWith(root)) throw new BusinessException(ErrorCode.FILE_40301, "非法文件路径");
        return normalized;
    }

    private FileMetadataVO toVO(FileMetadataEntity entity) {
        return new FileMetadataVO(String.valueOf(entity.getId()), entity.getOriginalName(), entity.getMimeType(),
                entity.getSizeBytes(), entity.getResourceType(),
                entity.getResourceId() == null ? null : String.valueOf(entity.getResourceId()), time.offset(entity.getCreatedAt()));
    }

    static String detectMime(byte[] header) {
        if (starts(header, new int[]{0xFF, 0xD8, 0xFF})) return "image/jpeg";
        if (starts(header, new int[]{0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A})) return "image/png";
        if (header.length >= 12 && new String(header, 0, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF")
                && new String(header, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP")) return "image/webp";
        if (starts(header, new int[]{0x25, 0x50, 0x44, 0x46, 0x2D})) return "application/pdf";
        throw new BusinessException(ErrorCode.FILE_41501);
    }

    private static boolean starts(byte[] bytes, int[] signature) {
        if (bytes.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++) if ((bytes[i] & 0xFF) != signature[i]) return false;
        return true;
    }
    private static String normalizeMime(String mime) {
        if (mime == null) return null;
        String value = mime.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        return "image/jpg".equals(value) ? "image/jpeg" : value;
    }
    private static String extension(String mime) {
        return switch (mime) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "application/pdf" -> ".pdf";
            default -> "";
        };
    }
    private static String safeName(String name) {
        String value = name == null ? "file" : name.replace('\\', '/');
        value = value.substring(value.lastIndexOf('/') + 1).replaceAll("[\\p{Cntrl}]", "").trim();
        if (value.isBlank()) value = "file";
        return value.length() <= 255 ? value : value.substring(value.length() - 255);
    }
    private static void deleteQuietly(Path path) {
        if (path != null) try { Files.deleteIfExists(path); } catch (IOException ignored) { }
    }
}
