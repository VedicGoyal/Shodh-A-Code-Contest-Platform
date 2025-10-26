package com.shodh.code.judge.worker;

public class JudgeExecutionException extends Exception {

    public JudgeExecutionException(String message) {
        super(message);
    }

    public JudgeExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
