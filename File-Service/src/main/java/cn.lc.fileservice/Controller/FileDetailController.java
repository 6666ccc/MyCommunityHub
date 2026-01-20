package cn.lc.fileservice.Controller;


import cn.lc.commonlibrary.Result.Result;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * @author lc
 */
@Slf4j
@RestController
@RequestMapping("/file")
public class FileDetailController {

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * 单文件上传
     * 流程：文件上传到腾讯云并返回文件的URL
     * <p>
     * x-file-storage 工作原理详解（学习必读）：
     * 1. 核心接口：FileStorageService 是框架的核心服务，负责所有文件操作。
     * 2. 构建上传信息：使用 .of(file) 将 Spring 的 MultipartFile 包装成框架可识别的对象。
     * 3. 配置参数：
     *    - .setPath("upload/")：指定文件在云存储 Bucket 中的目录。
     *    - .setPlatform("tencent-cos-1")：指定存储平台，对应 application.yml 中的配置项。
     * 4. 执行上传：调用 .upload() 方法。
     *    - 此时框架会调用底层 SDK（如腾讯云 COS SDK）将文件真正上传到云端。
     * 5. 自动记录元数据（关键）：
     *    - 上传成功后，x-file-storage 会自动查找并调用实现了 FileRecorder 接口的 Bean（本项目中是 MyFileRecorder）。
     *    - 它会把文件信息（URL、大小、文件名等）封装成 FileInfo 对象传给 MyFileRecorder.save()。
     *    - 我们在 MyFileRecorder.save() 中将这些信息保存到 MySQL 数据库。
     *    - 这样就实现了"业务代码只管上传，框架自动同步数据库"的解耦设计。
     */
    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) {
        FileInfo fileInfo = fileStorageService.of(file)
                .setPath("upload/")
                .setPlatform("tencent-cos-1")
                .upload();

        if (fileInfo != null) {
            return Result.success(fileInfo.getUrl());
        }
        return Result.error("上传失败");
    }

    /**
     * 批量上传文件
     * 支持一次性上传一个或多个文件，并返回所有文件的 URL 列表
     *
     * @param files 文件数组 (前端使用 form-data，key 为 "files")
     * @return 文件 URL 列表
     */
    @PostMapping("/uploads")
    public Result<List<String>> uploadBatch(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return Result.error("未选择任何文件");
        }

        List<String> urls = new ArrayList<>();

        // 遍历处理每个文件
        for (MultipartFile file : files) {
            // 这里复用 x-file-storage 的上传逻辑
            // 每次调用 .upload() 都会触发一次 MyFileRecorder.save()，
            // 所以数据库会自动插入多条记录，无需手动处理循环插入。
            FileInfo fileInfo = fileStorageService.of(file)
                    .setPath("upload/")
                    .setPlatform("tencent-cos-1")
                    .upload();

            if (fileInfo != null) {
                urls.add(fileInfo.getUrl());
            } else {
                log.error("文件 {} 上传失败", file.getOriginalFilename());
                // 可以选择抛出异常回滚，或者记录失败文件
            }
        }

        return Result.success(urls);
    }

    /**
     * 删除文件
     *
     * @param url 要删除的文件全路径
     *            流程：自动触发 MyFileRecorder.getByUrl() 获取详情 -> 腾讯云物理删除 -> 自动触发 MyFileRecorder.delete() 删数据库
     */
    @DeleteMapping("/delete")
    public String delete(@RequestParam("url") String url) {
        // 直接传入 URL，框架会自动完成：1.查库获取详情 2.删云端 3.删数据库
        boolean delete = fileStorageService.delete(url);
        return delete ? "同步删除成功（云端+数据库）！" : "删除失败，请检查文件是否存在！";
    }

}
