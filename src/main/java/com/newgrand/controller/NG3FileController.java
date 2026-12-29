package com.newgrand.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.model.file.UploadFormalEntity;
import com.newgrand.service.AttachmentService;
import com.newgrand.service.NG3FileService;
import com.newgrand.utils.i8util.I8ResultUtil;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Api(tags = "6.0附件下载接口")
@RequestMapping("/Attach")
@RestController
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class NG3FileController {


    private final NG3FileService ng3FileService;

    private final AttachmentService attachmentService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/previewByBill/{bustable}/{phid}")
    public JSONObject previewByBill(HttpServletResponse httpServletResponse, @PathVariable("phid") String phid, @PathVariable("bustable") String bustable) throws IOException {
        List<String> urls = ng3FileService.getPreviewImagesUrl( phid, bustable);
        JSONObject data = new JSONObject();
        data.put("data",urls);
        return data;
    }

    /**
     * @Description: TODO 通附件的返回附件的byte[]
     * @Param: [httpServletResponse, phid, fileName]
     * @return: byte[]
     * @Author: JiaMinquan
     * @Date: 2023/11/16 15:30
     */
    @GetMapping("/downloadByteByPhid/{phid}")
    public byte[] downloadByteByPhid(HttpServletResponse httpServletResponse, @PathVariable("phid") String phid, String fileName) throws IOException {
        byte[] fileByte = ng3FileService.getFileByte(httpServletResponse, "", phid, "", fileName, "");
        return fileByte;
    }

    /**
     * 用来下载文件的地址
     * 参数全部采用从地址来取的方式
     */
    @GetMapping("/DownloadByAsrFid/{asrFid}")
    void downloadByAsrFid(HttpServletResponse httpServletResponse, @PathVariable("asrFid") String asrFid, String fileName) throws IOException {
        ng3FileService.downLoad(httpServletResponse, asrFid, "", "", fileName, "");
    }


    /**
     * 用来下载文件的地址
     * 参数全部采用从地址来取的方式
     *
     * @param httpServletResponse 返回response
     * @throws IOException exception
     */
    @GetMapping("/DownloadByPhId/{phid}")
    void downloadByPhId(HttpServletResponse httpServletResponse, @PathVariable("phid") String phid, String fileName) throws IOException {
        ng3FileService.downLoad(httpServletResponse, "", phid, "", fileName, "");
    }

    /**
     * 用来下载文件的地址
     * 参数全部采用从地址来取的方式
     *
     * @param httpServletResponse 返回response
     * @throws IOException exception
     */
    @GetMapping("/Download/{asrCode}/{asrTable}/{fileName}")
    void download(HttpServletResponse httpServletResponse, @PathVariable("asrCode") String asrCode,
                  @PathVariable("asrTable") String asrTable,
                  @PathVariable("fileName") String fileName) throws IOException {
        ng3FileService.downLoad(httpServletResponse, "", "", asrCode, fileName, asrTable);
    }

    /**
     * @Description: TODO i8附件上传
     * @Param: [file, asrTable, asrCode, asrFill]
     * @return: com.newgrand.domain.model.I8ReturnModel
     * @Author: JiaMinquan
     * @Date: 2025/10/22 2:10
     */
    @PostMapping(value = "uploadfile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public I8ReturnModel uploadFile(@RequestParam("file") MultipartFile file,
                                    @RequestParam String asrTable,
                                    @RequestParam String asrCode,
                                    @RequestParam String asrFill) {
        try {
            // 创建上传实体
            UploadFormalEntity entity = new UploadFormalEntity();
            entity.setAsrTable(asrTable);//业务表
            entity.setAsrCode(asrCode);//业务单据主键
            List<Map<String, Object>> lrrmaps = jdbcTemplate.queryForList("select phid,bill_no,bill_name from hr_epm_main where bill_no = ? ", StrUtil.isNotBlank(asrFill) ? asrFill : "");
            if (lrrmaps.size() > 0) {
                entity.setAsrFill(String.valueOf(lrrmaps.get(0).get("bill_no")));//上传人编号
                entity.setAsrFillName(String.valueOf(lrrmaps.get(0).get("bill_name")));//上传人名称
            } else {
                entity.setAsrFill("api");//上传人编号
                entity.setAsrFillName("接口专用");//上传人名称
            }
            entity.setFileName(file.getOriginalFilename());//文件名
            // 调用上传服务
            return attachmentService.uploadFile(entity, file.getBytes());
        } catch (Exception e) {
            return I8ResultUtil.error("文件上传失败: " + e.getMessage());
        }
    }

    @PostMapping(value = "test-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String testUpload(@RequestParam("file") MultipartFile file) {
        // 几乎不做任何逻辑，直接返回
        return "Upload success! Size: " + file.getSize();
    }

}
