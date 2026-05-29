package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.LegalDocument;

/**
 * 文书上传服务接口
 */
public interface DocumentUploadService extends IService<LegalDocument> {

    /**
     * 上传文书文件
     *
     * @param caseId 案件ID
     * @param fileName 文件名
     * @param fileBytes 文件字节数组
     * @param uploadedBy 上传人
     * @return 文书ID
     */
    Long uploadDocument(String caseId, String fileName, byte[] fileBytes, String uploadedBy);

    /**
     * 批量上传文书
     *
     * @param caseId 案件ID
     * @param files 文件列表
     * @param uploadedBy 上传人
     * @return 上传成功的文书ID列表
     */
    java.util.List<Long> batchUploadDocuments(String caseId, java.util.List<java.io.File> files, String uploadedBy);

    /**
     * 校验文件格式
     *
     * @param fileName 文件名
     * @return 是否支持该格式
     */
    boolean validateFileFormat(String fileName);

    /**
     * 计算文件MD5
     *
     * @param fileBytes 文件字节数组
     * @return MD5值
     */
    String calculateFileMD5(byte[] fileBytes);

    /**
     * 检查是否重复文件
     *
     * @param md5 文件MD5
     * @return 是否存在
     */
    boolean isDuplicateFile(String md5);
}
