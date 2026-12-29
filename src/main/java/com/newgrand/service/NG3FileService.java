package com.newgrand.service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface NG3FileService {


    void downLoad(HttpServletResponse httpServletResponse, String asrFid, String phid, String asrCode, String fileName, String asrTable) throws IOException;

    byte[] getFileByte(HttpServletResponse httpServletResponse, String asrFid, String phid, String asrCode, String fileName, String asrTable) throws IOException;

    List<String> getPreviewImagesUrl(String phid,String busTable);

}
