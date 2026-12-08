package com.book.resale.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 物流信息返回对象。trace 是轨迹数组，每个元素 {time, status, statusName, content}。
 *
 * @author 徐诗灏
 */
@Schema(description = "物流信息")
public record LogisticsVO_徐诗灏(
        Long orderId,
        String expressCompany,
        String trackingNo,
        Integer logisticsStatus,
        @Schema(description = "物流状态中文名", example = "运输中") String logisticsStatusName,
        String receiverName,
        String receiverPhone,
        String receiverAddress,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime shipTime,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime receiveTime,
        List<Map<String, Object>> trace) {
}
