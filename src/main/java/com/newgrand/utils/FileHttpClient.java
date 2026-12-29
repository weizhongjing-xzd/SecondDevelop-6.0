package com.newgrand.utils;

import cn.hutool.core.io.IoUtil;
import com.newgrand.domain.model.ng3.FilePartNum;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;

import java.io.InputStream;
import java.util.concurrent.CompletableFuture;

public class FileHttpClient {


    /**
     * 数据库账套号 不带 NG
     */
    @Value("${i8.database}")
    private String dbToken;
    @Value("${i8.url}")
    private String i8Url;

    @Async("asyncServiceExecutor")
    public CompletableFuture<FilePartNum> getBytesAsync(String asrFid, int asrSeq) {
        byte[] bytes = getByte(asrFid, asrSeq);
        FilePartNum filePartNum = new FilePartNum();
        filePartNum.setBytes(bytes);
        filePartNum.setLength(bytes.length);
        filePartNum.setAsrSeq(asrSeq);
        return CompletableFuture.completedFuture(filePartNum);
    }

    public FilePartNum getBytesFuture(String asrFid, int asrSeq) {
        byte[] bytes = getByte(asrFid, asrSeq);
        FilePartNum filePartNum = new FilePartNum();
        filePartNum.setBytes(bytes);
        filePartNum.setLength(bytes.length);
        filePartNum.setAsrSeq(asrSeq);
        return filePartNum;
    }


    /**
     * 根据 asrFid 和 asrSeq 获取二进制数据
     *
     * @param asrFid 附件id
     * @param asrSeq 分片数
     * @return
     */
    private byte[] getByte(String asrFid, int asrSeq) {
        String url = i8Url + "/JFileSrv/api/getBufferByAsrFid?asrFid=" + asrFid + "&asrSeq=" + asrSeq;
        InputStream result = FileHttpClient.okHttpClientStream(url, dbToken);
        return IoUtil.readBytes(result);
    }

    protected String getTotalPartNum(String params) {
        return okHttpClient(i8Url + "/JFileSrv/api/getTotalPartNum?" + params, dbToken);
    }

    public static String okHttpClient(String url, String dbToken) {
        try {
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .build();
            Request request = new Request.Builder()
                    .url(url)
                    .method("GET", null)
                    .addHeader("dbToken", dbToken)
                    .addHeader("User-Agent", "UIP")
                    .build();
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                assert response.body() != null;
                return response.body().string();
            }
            throw new RuntimeException(response.message());
        } catch (Exception ex) {
            throw new RuntimeException("请求发送异常：" + ex.getMessage());
        }
    }

    public static InputStream okHttpClientStream(String url, String dbToken) {
        try {
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .build();
            Request request = new Request.Builder()
                    .url(url)
                    .method("GET", null)
                    .addHeader("dbToken", dbToken)
                    .addHeader("User-Agent", "UIP")
                    .build();
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                assert response.body() != null;
                return response.body().byteStream();
            }
            throw new RuntimeException(response.message());
        } catch (Exception ex) {
            throw new RuntimeException("请求发送异常：" + ex.getMessage());
        }
    }
}
