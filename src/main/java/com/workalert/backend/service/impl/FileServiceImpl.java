package com.workalert.backend.service.impl;

import com.workalert.backend.common.BusinessException;
import com.workalert.backend.common.ErrorCode;
import com.workalert.backend.domain.dto.EvidenceUploadResponse;
import com.workalert.backend.domain.entity.Evidence;
import com.workalert.backend.mapper.EvidenceMapper;
import com.workalert.backend.service.FileService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileServiceImpl implements FileService {
  private static final Logger log = LoggerFactory.getLogger(FileServiceImpl.class);
  private final EvidenceMapper evidenceMapper;

  @Value("${app.upload.base-path}")
  private String basePath;

  @Value("${app.upload.base-url}")
  private String baseUrl;

  public FileServiceImpl(EvidenceMapper evidenceMapper) {
    this.evidenceMapper = evidenceMapper;
  }

  /**
   * 图片上传
   * @param file 文件
   * @return 图片上传响应
   */
  @Override
  public EvidenceUploadResponse uploadEvidence(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      log.warn("上传文件为空");
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }
    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("image/")) {
      log.warn("上传文件类型不合法 contentType={}", contentType);
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }

    // 获取当前日期，用于构建文件存储的子目录
    LocalDate now = LocalDate.now();
    String subDir = now.getYear() + File.separator + now.getMonthValue() + File.separator + now.getDayOfMonth();
    // 构建完整的目录路径
    Path dir = Paths.get(basePath, subDir);
    try {
      // 如果目录不存在，则创建目录
      Files.createDirectories(dir);
      // 按日期分目录存储，避免单目录过多文件
      // 生成唯一的文件名，防止文件冲突
      String filename = UUID.randomUUID().toString().replace("-", "") + "." + getExtension(file.getOriginalFilename());
      // 构建目标文件路径
      Path target = dir.resolve(filename);
      // 将上传的文件保存到目标路径
      file.transferTo(target.toFile());
      // 构建文件的访问URL，将文件路径中的反斜杠替换为正斜杠以适应URL规范
      String url = baseUrl + "/" + subDir.replace("\\", "/") + "/" + filename;

      // 创建 Evidence实体并设置相关属性
      Evidence evidence = new Evidence();
      evidence.setUrl(url);
      evidence.setFilePath(target.toString());
      evidence.setSize(file.getSize());
      evidence.setSortOrder(0);
      // 将证据信息插入数据库
      evidenceMapper.insert(evidence);
      // 返回上传成功的响应，包含证据ID和访问URL
      return new EvidenceUploadResponse(evidence.getId(), url);
    } catch (IOException e) {
      // 捕获文件操作异常，记录错误日志并抛出业务异常
      log.error("上传文件失败 path={}", basePath, e);
      throw new BusinessException(ErrorCode.SERVER_ERROR);
    }
  }

  /**
   * 获取文件扩展名
   * @param name 文件名
   * @return 扩展名
   */
  private String getExtension(String name) {
    if (name == null || !name.contains(".")) {
      return "jpg";
    }
    return name.substring(name.lastIndexOf(".") + 1);
  }
}
