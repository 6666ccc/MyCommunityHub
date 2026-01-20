package cn.lc.fileservice.mapper;

import cn.lc.fileservice.POJO.FileDetail;
import org.apache.ibatis.annotations.*;

@Mapper
public interface FileMapper {

    @Insert("INSERT INTO file_detail (id, url, size, filename, original_filename, base_path, path, ext, content_type, platform, create_time) " +
            "VALUES (#{id}, #{url}, #{size}, #{filename}, #{originalFilename}, #{basePath}, #{path}, #{ext}, #{contentType}, #{platform}, #{createTime})")
    void insert(FileDetail detail);

    @Select("SELECT * FROM file_detail WHERE url = #{s}")
        // 注意：如果数据库字段名是下划线（create_time），而实体类是驼峰（createTime），
        // 且没开启驼峰自动转换，建议加上 @Results 或在 application.yml 开启 map-underscore-to-camel-case
    FileDetail getByUrl(String s);

    @Delete("DELETE FROM file_detail WHERE url = #{s}")
    void delete(String s);
}
