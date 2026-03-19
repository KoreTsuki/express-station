package com.expressstation.controller;

import cn.hutool.core.io.FileUtil;
import com.expressstation.config.UploadFileConfig;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.dto.file.UploadFileRequest;
import com.expressstation.model.entity.User;
import com.expressstation.model.enums.FileUploadBizEnum;
import com.expressstation.service.UserService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Locale;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/file")
@Slf4j
@CrossOrigin
public class FileController {

    @Resource
    private UserService userService;

    @PostMapping("/upload")
    public BaseResponse<String> uploadFile(@RequestPart("file") MultipartFile multipartFile,
            UploadFileRequest uploadFileRequest, HttpServletRequest request) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "file is empty");
        }
        if (uploadFileRequest == null || StringUtils.isBlank(uploadFileRequest.getBiz())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "upload biz is required");
        }
        FileUploadBizEnum bizEnum = FileUploadBizEnum.getEnumByValue(uploadFileRequest.getBiz());
        if (bizEnum == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        validFile(multipartFile, bizEnum);
        User loginUser = userService.getLoginUser(request);
        String uuid = RandomStringUtils.randomAlphanumeric(8);
        String originalFilename = FileUtil.getName(StringUtils.defaultIfBlank(multipartFile.getOriginalFilename(), "file"));
        String filename = uuid + "-" + originalFilename;
        Path uploadRoot = UploadFileConfig.getUploadRootPath()
                .resolve(bizEnum.getValue())
                .resolve(String.valueOf(loginUser.getId()));
        File targetFile;
        try {
            Files.createDirectories(uploadRoot);
            targetFile = uploadRoot.resolve(filename).toFile();
            multipartFile.transferTo(targetFile);
            return ResultUtils.success(String.format("/api/uploads/%s/%s/%s", bizEnum.getValue(), loginUser.getId(), filename));
        } catch (Exception e) {
            log.error("upload file error, targetDir={}", uploadRoot, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "upload failed");
        }
    }

    @GetMapping("/preview")
    public ResponseEntity<ByteArrayResource> previewFile(@RequestParam("url") String url) {
        if (StringUtils.isBlank(url)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "preview url is required");
        }
        Path filePath = resolvePreviewPath(url);
        if (filePath == null || !Files.exists(filePath) || Files.isDirectory(filePath)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "file not found");
        }
        try {
            String contentType = Files.probeContentType(filePath);
            if (StringUtils.isBlank(contentType)) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(filePath));
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filePath.getFileName() + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (IOException e) {
            log.error("preview file error, filePath={}", filePath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "preview failed");
        }
    }

    private void validFile(MultipartFile multipartFile, FileUploadBizEnum bizEnum) {
        long fileSize = multipartFile.getSize();
        String fileSuffix = StringUtils.lowerCase(FileUtil.getSuffix(multipartFile.getOriginalFilename()), Locale.ROOT);
        final long oneM = 1024 * 1024L;
        if (FileUploadBizEnum.USER_AVATAR.equals(bizEnum)) {
            if (fileSize > oneM) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "avatar file too large");
            }
            if (!Arrays.asList("jpeg", "jpg", "svg", "png", "webp").contains(fileSuffix)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "avatar file type error");
            }
            return;
        }
        if (fileSize > 5 * oneM) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "proof file too large");
        }
        if (!Arrays.asList("jpeg", "jpg", "png", "pdf", "webp").contains(fileSuffix)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "proof file type error");
        }
    }

    private Path resolvePreviewPath(String url) {
        String normalizedUrl = url.replace("\\", "/");
        if (normalizedUrl.startsWith("/api/uploads/")) {
            normalizedUrl = normalizedUrl.substring("/api".length());
        }
        if (normalizedUrl.startsWith("/uploads/")) {
            String relativePath = normalizedUrl.substring("/uploads/".length());
            Path currentPath = UploadFileConfig.getUploadRootPath().resolve(relativePath).normalize();
            if (currentPath.startsWith(UploadFileConfig.getUploadRootPath())) {
                return currentPath;
            }
            Path legacyPath = UploadFileConfig.getLegacyUploadRootPath().resolve(relativePath).normalize();
            if (legacyPath.startsWith(UploadFileConfig.getLegacyUploadRootPath())) {
                return legacyPath;
            }
            return null;
        }
        Path absolutePath = Paths.get(url).toAbsolutePath().normalize();
        if (absolutePath.startsWith(UploadFileConfig.getUploadRootPath())
                || absolutePath.startsWith(UploadFileConfig.getLegacyUploadRootPath())) {
            return absolutePath;
        }
        return null;
    }
}
