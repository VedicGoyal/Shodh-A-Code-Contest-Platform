package com.shodh.code.judge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "judge")
public class JudgeProperties {

    public enum ExecutorType {
        LOCAL,
        DOCKER
    }

    private ExecutorType executor = ExecutorType.LOCAL;
    private final Docker docker = new Docker();

    public ExecutorType getExecutor() {
        return executor;
    }

    public void setExecutor(ExecutorType executor) {
        this.executor = executor;
    }

    public Docker getDocker() {
        return docker;
    }

    public static class Docker {
        private String binary = "docker";
        private String image = "shodh-a-code-judge:latest";
        private String memory = "256m";
        private String cpus = "1";
        private long compileTimeoutSeconds = 10;
        private long runTimeoutSeconds = 5;
        private long pidsLimit = 128;
        private boolean networkIsolated = true;
        private boolean readOnlyRoot = true;
        private String user = "1000:1000";
        private String tmpfs = "/tmp:size=64M";

        public String getBinary() {
            return binary;
        }

        public void setBinary(String binary) {
            this.binary = binary;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getMemory() {
            return memory;
        }

        public void setMemory(String memory) {
            this.memory = memory;
        }

        public String getCpus() {
            return cpus;
        }

        public void setCpus(String cpus) {
            this.cpus = cpus;
        }

        public long getCompileTimeoutSeconds() {
            return compileTimeoutSeconds;
        }

        public void setCompileTimeoutSeconds(long compileTimeoutSeconds) {
            this.compileTimeoutSeconds = compileTimeoutSeconds;
        }

        public long getRunTimeoutSeconds() {
            return runTimeoutSeconds;
        }

        public void setRunTimeoutSeconds(long runTimeoutSeconds) {
            this.runTimeoutSeconds = runTimeoutSeconds;
        }

        public long getPidsLimit() {
            return pidsLimit;
        }

        public void setPidsLimit(long pidsLimit) {
            this.pidsLimit = pidsLimit;
        }

        public boolean isNetworkIsolated() {
            return networkIsolated;
        }

        public void setNetworkIsolated(boolean networkIsolated) {
            this.networkIsolated = networkIsolated;
        }

        public boolean isReadOnlyRoot() {
            return readOnlyRoot;
        }

        public void setReadOnlyRoot(boolean readOnlyRoot) {
            this.readOnlyRoot = readOnlyRoot;
        }

        public String getUser() {
            return user;
        }

        public void setUser(String user) {
            this.user = user;
        }

        public String getTmpfs() {
            return tmpfs;
        }

        public void setTmpfs(String tmpfs) {
            this.tmpfs = tmpfs;
        }
    }
}
