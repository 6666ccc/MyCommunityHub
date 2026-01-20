package cn.lc.commonlibrary.RabbitEvent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lc
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeleteImagesEvent {
    private Long articleId;
    private List<String> imageUrls;
}
