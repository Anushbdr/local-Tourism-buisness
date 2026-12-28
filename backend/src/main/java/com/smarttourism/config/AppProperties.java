package com.smarttourism.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String uploadDir = "../uploads";
    private String frontendDir = "..";
    private boolean seedDemoData = true;
    private long maxImageSizeBytes = 5_242_880L;

    public String getUploadDir() { return uploadDir; }
    public void setUploadDir(String uploadDir) { this.uploadDir = uploadDir; }

    public String getFrontendDir() { return frontendDir; }
    public void setFrontendDir(String frontendDir) { this.frontendDir = frontendDir; }

    public boolean isSeedDemoData() { return seedDemoData; }
    public void setSeedDemoData(boolean seedDemoData) { this.seedDemoData = seedDemoData; }

    public long getMaxImageSizeBytes() { return maxImageSizeBytes; }
    public void setMaxImageSizeBytes(long maxImageSizeBytes) { this.maxImageSizeBytes = maxImageSizeBytes; }
}
