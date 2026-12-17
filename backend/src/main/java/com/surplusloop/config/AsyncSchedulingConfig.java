package com.surplusloop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/** @Scheduled (rezervasyon süre dolma — Emircan) ve @Async (eşleşme bildirimi — Polat) için. */
@Configuration
@EnableScheduling
@EnableAsync
public class AsyncSchedulingConfig {
}
