package com.sembunly.vype.modules.media.config;

import jakarta.validation.constraints.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

import java.net.URI;
import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.r2")
public record R2Properties(
        @NotNull URI endpoint,
        @NotBlank String accessKeyId,
        @NotBlank String secretAccessKey,
        @NotBlank @Size(max = 100) String bucket,
        @NotBlank String region,
        @NotNull Duration presignTtl,
        @NotNull DataSize maxImageSize,
        @NotNull DataSize maxVideoSize,
        @Positive long maxImagePixels) {

    public R2Properties {
        if (endpoint != null && (!"https".equalsIgnoreCase(endpoint.getScheme()) || endpoint.getHost() == null))
            throw new IllegalArgumentException("R2 endpoint must be a valid HTTPS URL");
        if (presignTtl != null && (presignTtl.isZero() || presignTtl.isNegative()
                || presignTtl.compareTo(Duration.ofDays(7)) > 0))
            throw new IllegalArgumentException("R2 presign TTL must be between 1 second and 7 days");
        if (maxImageSize != null && maxImageSize.toBytes() <= 0)
            throw new IllegalArgumentException("R2 maximum image size must be positive");
        if (maxVideoSize != null && maxVideoSize.toBytes() <= 0)
            throw new IllegalArgumentException("R2 maximum video size must be positive");
    }

    @Override
    public String toString() {
        return "R2Properties[endpoint=" + endpoint + ", bucket=" + bucket + ", region=" + region
                + ", presignTtl=" + presignTtl + ", credentials=***]";
    }
}
