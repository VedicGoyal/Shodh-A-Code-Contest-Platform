package com.shodh.code.contest.service;

public class ContestNotFoundException extends RuntimeException {

    public ContestNotFoundException(String contestId) {
        super("Contest not found: " + contestId);
    }
}
