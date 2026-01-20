package cn.lc.postservice.POJO;

import lombok.Data;

@Data
public class Tage {
   private Long id;
   private String tagName;
   private String description;
   private Long postCount;
   private String createTime;
}
