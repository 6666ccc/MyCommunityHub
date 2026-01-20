package cn.lc.fileservice.Service.Impl;

import cn.lc.fileservice.POJO.FileDetail;
import cn.lc.fileservice.Service.FileDetailService;
import cn.lc.fileservice.mapper.FileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FileDetailServiceImpl implements FileDetailService {
    @Autowired
    private FileMapper fileMapper;

    @Override
    public boolean save(FileDetail detail) {
        fileMapper.insert(detail);
        return true;
    }

    @Override
    public FileDetail getByUrl(String s) {
        return fileMapper.getByUrl(s);
    }

    @Override
    public boolean remove(String s) {

        fileMapper.delete(s);
        return true;
    }
}