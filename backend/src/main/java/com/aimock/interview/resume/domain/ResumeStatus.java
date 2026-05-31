package com.aimock.interview.resume.domain;

/** Lifecycle of an uploaded resume. */
public enum ResumeStatus {
    /** File stored, not yet parsed. */
    UPLOADED,
    /** Text successfully extracted from the PDF. */
    PARSED,
    /** AI skill analysis completed. */
    ANALYZED,
    /** Parsing or analysis failed. */
    FAILED
}
