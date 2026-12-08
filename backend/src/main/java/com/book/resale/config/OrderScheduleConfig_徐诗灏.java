package com.book.resale.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 打开 Spring 的定时任务开关，让 OrderTimeoutTask_徐诗灏 里的 @Scheduled 方法生效。
 *
 * @author 徐诗灏
 */
@Configuration
@EnableScheduling
public class OrderScheduleConfig_徐诗灏 {
}
