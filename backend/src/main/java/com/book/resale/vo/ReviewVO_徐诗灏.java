package com.book.resale.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价返回对象。匿名评价的 nickname 固定显示"匿名用户"。
 *
 * @author 徐诗灏
 */
@Schema(description = "图书评价")
public record ReviewVO_徐诗灏(
        Long id,
        Long orderId,
        Long orderItemId,
        Long bookId,
        Integer rating,
        String content,
        List<String> imageUrls,
        Integer isAnonymous,
        @Schema(description = "评价人昵称；匿名时为\"匿名用户\"") String nickname,
        String replyContent,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createTime) {
}
