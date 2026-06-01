package com.aimock.interview.interview.domain;

/**
 * Difficulty for a session or an individual question. {@code MIXED} is only valid
 * at the session level (it tells the generator to vary per-question difficulty);
 * individual questions are always EASY/MEDIUM/HARD.
 */
public enum Difficulty {
    EASY,
    MEDIUM,
    HARD,
    MIXED
}
