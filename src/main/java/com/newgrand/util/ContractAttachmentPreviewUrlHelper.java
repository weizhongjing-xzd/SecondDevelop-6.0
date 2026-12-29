package com.newgrand.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Locale;

/**
 * 合同推送 fileList.fileUrl：文件服务直链 /file/{asr_fid}.{后缀}?asr_fid=
 */
public final class ContractAttachmentPreviewUrlHelper {

    private ContractAttachmentPreviewUrlHelper() {
    }

    /**
     * @param fileServiceBaseUrl 如 http://10.106.255.90:8002
     * @param asrFid             attachment_record.asr_fid
     * @param attachmentFileName attachment_record.asr_name（用于取实际后缀）
     */
    public static String buildFileUrl(String fileServiceBaseUrl, String asrFid, String attachmentFileName) {
        String fid = StringUtils.trimToEmpty(asrFid);
        if (StringUtils.isBlank(fid)) {
            return "";
        }
        String ext = extensionFromFileName(attachmentFileName);
        if (StringUtils.isBlank(ext)) {
            return "";
        }
        String fileBase = StringUtils.removeEnd(StringUtils.trimToEmpty(fileServiceBaseUrl), "/");
        if (StringUtils.isBlank(fileBase)) {
            return "";
        }
        return fileBase + "/file/" + fid + "." + ext + "?asr_fid=" + fid;
    }

    public static String extensionFromFileName(String fileName) {
        String name = StringUtils.trimToEmpty(fileName);
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot >= name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}