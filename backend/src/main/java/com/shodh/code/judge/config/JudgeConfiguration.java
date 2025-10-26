package com.shodh.code.judge.config;

import com.shodh.code.judge.worker.DockerJudgeExecutor;
import com.shodh.code.judge.worker.JudgeExecutor;
import com.shodh.code.judge.worker.LocalJudgeExecutor;
import com.shodh.code.judge.worker.SubmissionJudgeWorker;
import com.shodh.code.leaderboard.LeaderboardCache;
import com.shodh.code.submission.domain.SubmissionRepository;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JudgeProperties.class)
public class JudgeConfiguration {

    @Bean
    public JudgeExecutor judgeExecutor(JudgeProperties properties) {
        return switch (properties.getExecutor()) {
            case DOCKER -> new DockerJudgeExecutor(properties.getDocker());
            case LOCAL -> new LocalJudgeExecutor();
        };
    }

    @Bean
    public SubmissionJudgeWorker submissionJudgeWorker(
            SubmissionRepository submissionRepository,
            JudgeExecutor judgeExecutor,
            LeaderboardCache leaderboardCache) {
        return new SubmissionJudgeWorker(submissionRepository, judgeExecutor, leaderboardCache);
    }
}
