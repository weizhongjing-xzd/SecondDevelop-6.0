package com.newgrand.service;

import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.model.file.UploadFormalEntity;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/8/11 17:38
 */
public interface AttachmentService {

    void downLoad(HttpServletResponse httpServletResponse, String asr_code, String asr_table, String asr_attach_table, String asr_filename) throws IOException;

    void downLoadByPhid(HttpServletResponse httpServletResponse, String phid) throws IOException;

    void downLoadByAsrFid(HttpServletResponse httpServletResponse, String asrFid) throws IOException;

    void downLoadByFileInfo(HttpServletResponse httpServletResponse, String asrCode, String fileName, String asrTable) throws IOException;

    byte[] getFileByteByPhid(String phid);

    byte[] getFileByteByAsrFid(String asrFid);

    byte[] getFileByteByFileInfo(String asrCode, String fileName, String asrTable);

    I8ReturnModel uploadFile(UploadFormalEntity entity, byte[] fileBytes) throws Exception;

}
