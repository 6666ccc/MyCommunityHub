package cn.lc.fileservice.Feign;


import cn.lc.commonlibrary.Result.Result;
import cn.lc.fileservice.Feign.fallback.PostFeignClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "post-service", fallbackFactory = PostFeignClientFallbackFactory.class)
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
