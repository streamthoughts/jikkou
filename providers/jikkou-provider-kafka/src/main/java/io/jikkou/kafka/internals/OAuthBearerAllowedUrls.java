/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.kafka.internals;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.apache.kafka.common.config.SaslConfigs;

/**
 * Allows the Kafka client to access the OAuth token endpoint defined in the client configuration.
 * <p>
 * Kafka only accesses the URLs listed in a JVM system property, to protect applications that accept client
 * configurations from untrusted users. The Jikkou configuration is trusted, so the endpoint is allowed implicitly.
 *
 * @since 1.2.0
 */
public final class OAuthBearerAllowedUrls {

    private static final String ALLOWED_URLS_PROPERTY = "org.apache.kafka.sasl.oauthbearer.allowed.urls";

    private OAuthBearerAllowedUrls() {
    }

    /**
     * Adds the token endpoint of the given client configuration, if any, to the Kafka system property.
     * <p>
     * The property is shared by all the Kafka clients of the JVM. Hence, URLs are only added, never removed, so that
     * providers configured for different clusters do not override each other.
     *
     * @param clientConfig the Kafka client configuration.
     */
    public static synchronized void allowTokenEndpoint(final Map<String, Object> clientConfig) {
        Object tokenEndpoint = clientConfig.get(SaslConfigs.SASL_OAUTHBEARER_TOKEN_ENDPOINT_URL);
        if (tokenEndpoint == null || tokenEndpoint.toString().isBlank()) {
            return;
        }
        String alreadyAllowed = System.getProperty(ALLOWED_URLS_PROPERTY, "");

        Set<String> allowed = new LinkedHashSet<>();
        Stream.concat(Arrays.stream(alreadyAllowed.split(",")), Stream.of(tokenEndpoint.toString()))
            .map(String::trim)
            .filter(url -> !url.isEmpty())
            .forEach(allowed::add);

        System.setProperty(ALLOWED_URLS_PROPERTY, String.join(",", allowed));
    }
}
