package cn.lc.fileservice.POJO;

import lombok.Data;
import java.util.Date;


@Data
public class FileDetail {
    private String id;
    private String url;
    private Long size;
    private String filename;
    private String originalFilename;
    private String basePath;
    private String path;
    private String ext;
    private String contentType;
    private String platform;
    private String thUrl;
    private String thFilename;
    private Long thSize;
    private String thContentType;
    private String objectId;
    private String objectType;
    private String metadata;
    private String userMetadata;
    private String thMetadata;
    private String thUserMetadata;
    private String attr;
    private Date createTime;

}
