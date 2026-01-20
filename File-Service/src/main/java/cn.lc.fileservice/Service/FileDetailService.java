package cn.lc.fileservice.Service;

import cn.lc.fileservice.POJO.FileDetail;
import org.springframework.stereotype.Service;

@Service
public interface FileDetailService {
    boolean save(FileDetail detail);

    FileDetail getByUrl(String s);

    boolean remove(String url);
}
