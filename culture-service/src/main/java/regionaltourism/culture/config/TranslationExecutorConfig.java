package regionaltourism.culture.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class TranslationExecutorConfig {
    @Bean(name = "cultureTranslationExecutor")
    public ThreadPoolTaskExecutor cultureTranslationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("culture-translation-");
        executor.initialize();
        return executor;
    }
}
