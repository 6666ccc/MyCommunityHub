package cn.lc.fileservice.Util;

import cn.hutool.core.bean.BeanUtil;
import cn.lc.fileservice.POJO.FileDetail;
import cn.lc.fileservice.Service.FileDetailService;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.recorder.FileRecorder;
import org.dromara.x.file.storage.core.upload.FilePartInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MyFileRecorder implements FileRecorder {

    @Autowired
    private FileDetailService fileDetailService;

    /**
     * 保存文件信息到数据库
     */
    @Override
    public boolean save(FileInfo fileInfo) {
        // 将 FileInfo 对象转换为你的实体类（可以使用 BeanUtil 拷贝）
        FileDetail detail = BeanUtil.copyProperties(fileInfo, FileDetail.class);
        return fileDetailService.save(detail);
    }

    @Override
    public void update(FileInfo fileInfo) {

    }

    @Override
    public FileInfo getByUrl(String s) {
        FileDetail detail = fileDetailService.getByUrl(s);
        if (detail == null) {
            return null;
        }
        log.info("从数据库查询到的文件详情: {}", detail);
        // 【关键】必须把查到的数据库实体转回 FileInfo 对象返回给框架
        return BeanUtil.copyProperties(detail, FileInfo.class);
    }


    /**
     * 从数据库删除文件记录
     */
    @Override
    public boolean delete(String url) {
        return fileDetailService.remove(url);
    }

    @Override
    public void saveFilePart(FilePartInfo filePartInfo) {

    }

    @Override
    public void deleteFilePartByUploadId(String s) {

    }
}