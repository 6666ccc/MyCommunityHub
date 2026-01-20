package cn.lc.postservice.Mapper;


import cn.lc.postservice.POJO.Post;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;

@Mapper
public interface PostMapper {

    Long insertPost(Post post);

    ArrayList<Post> listPosts(int pageNum, int pageSize, String keyword);

    int delectPost(Long id);

    Post getPostById(long id);

    int addViews(long id);

    int updatePost(Long id, Post post);

    void inserImage(String url, long postId);

    ArrayList<String> getImageUrls(Long id);

    int delectPostImage(Long articleId);


    // 在 PostMapper 中添加
    @Insert("INSERT INTO post_likes(user_id, post_id) VALUES(#{userId}, #{postId})")
    int insertLike(@Param("userId") Long userId, @Param("postId") Long postId);

    @Delete("DELETE FROM post_likes WHERE user_id = #{userId} AND post_id = #{postId}")
    int deleteLike(@Param("userId") Long userId, @Param("postId") Long postId);

    @Insert("INSERT INTO post_collections(user_id, post_id) VALUES(#{userId}, #{postId})")
    int insertCollection(@Param("userId") Long userId, @Param("postId") Long postId);

    @Delete("DELETE FROM post_collections WHERE user_id = #{userId} AND post_id = #{postId}")
    int deleteCollection(@Param("userId") Long userId, @Param("postId") Long postId);

    void updatePostLike(Long postId, Integer changeCount);

    void updatePostCollect(Long postId, Integer changeCount);
}
