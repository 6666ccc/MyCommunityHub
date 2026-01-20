package cn.lc.fileservice.Feign;


import com.alibaba.nacos.api.model.v2.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient("post-service")
public interface PostFeignClient {
    /**
     * 上传图片的url
     *舍弃,打算通过前端来调用该接口
     * @param url
     */
    @PostMapping("/post/upload")
    Result<String> upload(
            @RequestParam("url") String url,
            @RequestParam("postId") long postId
    );
}
