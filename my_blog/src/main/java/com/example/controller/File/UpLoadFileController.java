package com.example.controller.File;

import com.example.common.api.ApiResult;
import com.example.model.vo.FileMetaVO;
import com.example.utils.AliOSSUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
public class UpLoadFileController {
    @Autowired
    private AliOSSUtils aliOSSUtils;

    //初始版本，只将文件上传到阿里云oss
    @PostMapping("/uploadToOss")
    public ApiResult uploadToAliOss(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return ApiResult.failed("文件不能为空");
        }
        log.info("文件上传:{}", file.getOriginalFilename());

        String url = aliOSSUtils.upload(file);
        return ApiResult.success(url);
    }


}
