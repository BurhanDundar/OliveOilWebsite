package com.zeytinova.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Zamanlanmış bakım işlerini (@Scheduled) etkinleştirir. */
@Configuration
@EnableScheduling
class SchedulingConfig {
}
