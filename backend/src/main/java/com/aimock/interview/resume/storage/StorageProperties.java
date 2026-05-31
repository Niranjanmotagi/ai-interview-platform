package com.aimock.interview.resume.storage;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** File storage configuration bound from {@code app.storage.*}. */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    /** Directory (relative to the working dir or absolute) where resume PDFs are stored. */
    private String resumeDir = "uploads/resumes";
}
