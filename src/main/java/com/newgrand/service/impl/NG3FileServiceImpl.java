package com.newgrand.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.newgrand.domain.dbo.AttachmentRecord;
import com.newgrand.domain.model.ng3.FilePartNum;
import com.newgrand.domain.model.ng3.FileSdkResult;
import com.newgrand.mapper.AttachmentRecordMapper;
import com.newgrand.service.NG3FileService;
import com.newgrand.utils.FileHttpClient;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.i8util.I8RequestNew;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class NG3FileServiceImpl extends FileHttpClient implements NG3FileService {


    private static final Logger log = LoggerFactory.getLogger(NG3FileServiceImpl.class);

    @Autowired
    private AttachmentRecordMapper attachmentRecordMapper;

    @Autowired
    private I8RequestNew i8RequestNew;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${i8.url}")
    private String url;


    @Override
    public void downLoad(HttpServletResponse httpServletResponse, String asrFid, String phid, String asrCode, String fileName, String asrTable) throws IOException {
        byte[] bytes = getTotalPartNum(asrFid, phid, asrCode, fileName, asrTable);
        if (StringUtils.isEmpty(fileName)) {
            if (StringUtils.isNotEmpty(phid)) {
                AttachmentRecord attachmentRecord = attachmentRecordMapper.selectById(phid);
                fileName = attachmentRecord.getAsr_name();
            } else {
                AttachmentRecord attachmentRecord = attachmentRecordMapper.selectOne(Wrappers.lambdaQuery(AttachmentRecord.class)
                        .eq(AttachmentRecord::getAsr_fid, asrFid));
                fileName = attachmentRecord.getAsr_name();
            }
        } else {
            fileName = URLDecoder.decode(fileName, "UTF-8");
        }
        //设置响应体保证自动下载
        httpServletResponse.setHeader("content-type", "application/octet-stream");
        httpServletResponse.setContentType("application/octet-stream");
        httpServletResponse.setCharacterEncoding("UTF-8");
        httpServletResponse.addHeader("Content-Length", bytes.length + "");
        // 下载文件能正常显示中文
        httpServletResponse.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
        ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();
        InputStream inputStream = new ByteArrayInputStream(bytes);
        byte[] c = new byte[2048]; //缓冲
        int length;
        while ((length = inputStream.read(c)) > 0) { //将数据读入缓冲
            servletOutputStream.write(c, 0, length); //将缓冲写入返回
        }

        servletOutputStream.flush();
        servletOutputStream.close();
    }

    @Override
    public byte[] getFileByte(HttpServletResponse httpServletResponse, String asrFid, String phid, String asrCode, String fileName, String asrTable) throws IOException {
        byte[] bytes = getTotalPartNum(asrFid, phid, asrCode, fileName, asrTable);
        InputStream inputStream = new ByteArrayInputStream(bytes);
        byte[] c = new byte[2048]; //缓冲
        return bytes;
    }

    /**
     * 获取附件分片方法
     */
    public byte[] getTotalPartNum(String asrFid, String phid, String asrCode, String fileName, String asrTable) {
        try {
            String params;
            if (StringUtils.isEmpty(asrFid) && StringUtils.isEmpty(phid)) {
                if (StringUtils.isEmpty(asrCode)) {
                    throw new RuntimeException("asrCode 不能为空或null");
                }
                if (StringUtils.isEmpty(asrTable)) {
                    throw new RuntimeException("asrTable 不能为空或null");
                }
                if (StringUtils.isEmpty(fileName)) {
                    throw new RuntimeException("fileName 不能为空或null");
                }
                params = "asrCode=" + asrCode + "&asrTable=" + asrTable + "&fileName=" + fileName;
            } else {
                if (StringUtils.isNotEmpty(phid)) {
                    params = "phid=" + phid;
                } else {
                    params = "asrFid=" + asrFid;
                }
            }
            String result = getTotalPartNum(params);
            FileSdkResult<FilePartNum> fileSdkResult = JSONObject.parseObject(result, new TypeReference<FileSdkResult<FilePartNum>>() {
            });
            if (fileSdkResult.getCode() == 200) {
                FilePartNum filePartNum = fileSdkResult.getData();
                asrFid = filePartNum.getAsrFid();
                //分片总数
                int blockNum = filePartNum.getBlockNum();
                return getBytes(asrFid, blockNum);
            }
            throw new RuntimeException(fileSdkResult.getMessage());
        } catch (Exception ex) {
            log.error("获取附件失败：" + ex.getMessage());
            throw new RuntimeException("获取附件失败：" + ex.getMessage());
        }
    }

    /**
     * 获取附件二进制数据
     *
     * @param asrFid
     * @param blockNum
     * @return
     */
    private byte[] getBytes(String asrFid, int blockNum) {
        List<FilePartNum> filePartNumList = getFilePartNumList(asrFid, blockNum);
        int lenth = filePartNumList.stream().mapToInt(FilePartNum::getLength).sum();
        filePartNumList = filePartNumList.stream().sorted(Comparator.comparing(FilePartNum::getAsrSeq)).collect(Collectors.toList());
        byte[] resultBytes = new byte[lenth];
        lenth = 0;
        for (FilePartNum item : filePartNumList) {
            System.arraycopy(item.getBytes(), 0, resultBytes, lenth, item.getBytes().length);
            lenth += item.getBytes().length;
        }
        return resultBytes;
    }

    private List<FilePartNum> getFilePartNumList(String asrFid, int blockNum) {
        List<FilePartNum> filePartNumList = new ArrayList<>();
        List<CompletableFuture<FilePartNum>> futures = new ArrayList<>();
        for (int i = 0; i < blockNum; i++) {
            int finalI = i;
            futures.add(CompletableFuture.supplyAsync(() -> getBytesFuture(asrFid, finalI)));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        for (CompletableFuture<FilePartNum> future : futures) {
            try {
                filePartNumList.add(future.get());
            } catch (Exception ignored) {
            }
        }
        return filePartNumList;
    }

    @Override

    public List<String> getPreviewImagesUrl(String phid, String busTable) {
        // 1. 参数校验
        if (phid == null || busTable == null) {
            return Collections.emptyList();
        }

        // 2. 构建查询条件
        LambdaQueryWrapper<AttachmentRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AttachmentRecord::getAsr_code, phid)
                .eq(AttachmentRecord::getAsr_table, busTable);

        List<AttachmentRecord> files = attachmentRecordMapper.selectList(queryWrapper);

        // 3. 快速返回：如果没有文件，直接返回空列表，避免后续无效操作
        if (CollectionUtils.isEmpty(files)) {
            return Collections.emptyList();
        }

        // 4. 提取关键信息 (使用 Stream API)
        // 提取所有 phid 列表
        List<String> phidList = files.stream()
                .map(AttachmentRecord::getPhid)
                .collect(Collectors.toList());

        if (phidList.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取 busType (假设同一条记录下的附件类型一致，取第一个非空的即可)
        String busType = files.stream()
                .map(AttachmentRecord::getBustypecode)
                .filter(type -> type != null && !type.isEmpty())
                .findFirst()
                .orElse("");

        // 5. 调用底层服务获取 URL 映射
        // 建议将 "0001" 提取为常量，例如：Constant.DEFAULT_APP_ID
        String jsonResponse = getUrls("0001", phidList, busType);

        // 6. 解析 JSON 并映射结果
        if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
            return Collections.emptyList();
        }

        JSONObject dataMap;
        try {
            dataMap = JSONObject.parseObject(jsonResponse);
        } catch (Exception e) {
            log.error("解析图片地址响应失败: {}", jsonResponse, e);
            return Collections.emptyList();
        }

        // 7. 构建最终结果列表
        // 逻辑：遍历原始文件列表，从 dataMap 中获取对应的 URL。
        // 优点：保持了原始文件的顺序。如果某个文件没拿到 URL，可以根据业务需求选择跳过或放 null。
        return files.stream()
                .map(file -> {
                    String pid = file.getPhid();
                    if (pid == null || !dataMap.containsKey(pid)) {
                        return null; // 或者返回默认占位图 URL
                    }
                    return dataMap.getString(pid);
                })
                .filter(url -> url != null && !url.isEmpty()) // 过滤掉无效的 URL
                .collect(Collectors.toList());
    }

    public String getUrls( String dbToken ,List<String> phids,String busType) {
        try {
            String token = i8RequestNew.getToken("A00");
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .build();
            MediaType mediaType = MediaType.parse("application/json");
            Map<String,Object> data = new HashMap<>();
            data.put("wmDisabled","0");
            data.put("billWM","");
            data.put("phid",phids);
            data.put("loginId","2700000000000006");
            data.put("orgId","2700000000000003");
            data.put("busTypeCode",busType);
            RequestBody body = RequestBody.create(mediaType, JSONObject.toJSONString(data));
            Request request = new Request.Builder()
                    .url(url+"/JFileSrv/api/getPreviewUrlByPhid")
                    .method("POST", body)
                    .addHeader("dbToken", dbToken)
                    .addHeader("Authorization", token)
                    .build();
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                String rawResponse = response.body().string();
                JSONObject rep = JSONObject.parseObject(rawResponse);
                return rep.get("data").toString();
            }
            throw new RuntimeException(response.message());
        } catch (Exception ex) {
            throw new RuntimeException("请求发送异常：" + ex.getMessage());
        }
    }

}
