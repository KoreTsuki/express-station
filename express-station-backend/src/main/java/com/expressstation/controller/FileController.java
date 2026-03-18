package com.expressstation.controller;

import cn.hutool.core.io.FileUtil;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.dto.file.UploadFileRequest;
import com.expressstation.model.entity.User;
import com.expressstation.model.enums.FileUploadBizEnum;
import com.expressstation.service.UserService;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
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
        String originalFilename = FileUtil.getName(multipartFile.getOriginalFilename());
        String filename = uuid + "-" + originalFilename;
        Path uploadRoot = Paths.get(System.getProperty("user.dir"), "uploads", bizEnum.getValue(), String.valueOf(loginUser.getId()));
        File targetFile;
        try {
            Files.createDirectories(uploadRoot);
            targetFile = uploadRoot.resolve(filename).toFile();
            multipartFile.transferTo(targetFile);
            return ResultUtils.success(targetFile.getAbsolutePath());
        } catch (Exception e) {
            log.error("upload file error, targetDir={}", uploadRoot, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "upload failed");
        }
    }

    private void validFile(MultipartFile multipartFile, FileUploadBizEnum bizEnum) {
        long fileSize = multipartFile.getSize();
        String fileSuffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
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
}
