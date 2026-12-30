/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.kafka.internals;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import io.jikkou.core.config.Configuration;
import io.jikkou.core.extension.ExtensionContext;
import io.jikkou.kafka.KafkaExtensionProvider;
import io.jikkou.kafka.reporter.KafkaChangeReporter;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.stream.StreamSupport;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.common.config.SaslConfigs;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

class KafkaOAuthBearerClientTest {

    private static final String ALLOWED_URLS_PROPERTY = "org.apache.kafka.sasl.oauthbearer.allowed.urls";
    private static final String REACHABILITY_METADATA =
        "/META-INF/native-image/io.jikkou/jikkou-extension-kafka/reachability-metadata.json";

    private HttpServer server;
    private String tokenEndpointUrl;
    private String previousAllowedUrls;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/token", exchange -> {
            byte[] body = "{\"access_token\":\"%s\"}".formatted(newAccessToken()).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        tokenEndpointUrl = "http://%s:%d/token".formatted(
            server.getAddress().getAddress().getHostAddress(), server.getAddress().getPort());
        previousAllowedUrls = System.getProperty(ALLOWED_URLS_PROPERTY);
        System.clearProperty(ALLOWED_URLS_PROPERTY);
    }

    @AfterEach
    void tearDown() {
        if (previousAllowedUrls == null) {
            System.clearProperty(ALLOWED_URLS_PROPERTY);
        } else {
            System.setProperty(ALLOWED_URLS_PROPERTY, previousAllowedUrls);
        }
        server.stop(0);
    }

    @Test
    void shouldCreateAdminClientWhenOAuthBearerIsConfigured() {
        KafkaExtensionProvider provider = newProvider(clientConfig());

        Assertions.assertDoesNotThrow(() -> provider.newAdminClientFactory().createAdminClient().close());
    }

    @Test
    void shouldKeepAlreadyAllowedUrlsWhenConfiguringSeveralProviders() {
        System.setProperty(ALLOWED_URLS_PROPERTY, "https://a/token, https://b/token");

        newProvider(Map.of(SaslConfigs.SASL_OAUTHBEARER_TOKEN_ENDPOINT_URL, "https://b/token"));
        newProvider(Map.of(SaslConfigs.SASL_OAUTHBEARER_TOKEN_ENDPOINT_URL, "https://c/token"));

        Assertions.assertEquals(
            "https://a/token,https://b/token,https://c/token", System.getProperty(ALLOWED_URLS_PROPERTY));
    }

    @Test
    void shouldNotAllowAnyUrlWhenTokenEndpointIsNotConfigured() {
        newProvider(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, "127.0.0.1:1"));

        Assertions.assertNull(System.getProperty(ALLOWED_URLS_PROPERTY));
    }

    @Test
    void shouldAllowTokenEndpointFromChangeReporterClientConfig() {
        ExtensionContext context = Mockito.mock(ExtensionContext.class);
        Mockito.when(context.configuration()).thenReturn(Configuration.from(
            Map.of("kafka.client", Map.of(SaslConfigs.SASL_OAUTHBEARER_TOKEN_ENDPOINT_URL, tokenEndpointUrl))));

        new KafkaChangeReporter().init(context);

        Assertions.assertEquals(tokenEndpointUrl, System.getProperty(ALLOWED_URLS_PROPERTY));
    }

    private static KafkaExtensionProvider newProvider(Map<String, Object> clientConfig) {
        KafkaExtensionProvider provider = new KafkaExtensionProvider();
        provider.configure(Configuration.from(Map.of("client", clientConfig)));
        return provider;
    }

    private Map<String, Object> clientConfig() {
        return Map.of(
            // The login happens on client creation, so no broker is required.
            AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, "127.0.0.1:1",
            AdminClientConfig.SECURITY_PROTOCOL_CONFIG, "SASL_PLAINTEXT",
            SaslConfigs.SASL_MECHANISM, "OAUTHBEARER",
            SaslConfigs.SASL_LOGIN_CALLBACK_HANDLER_CLASS,
            "org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginCallbackHandler",
            SaslConfigs.SASL_OAUTHBEARER_TOKEN_ENDPOINT_URL, tokenEndpointUrl,
            SaslConfigs.SASL_JAAS_CONFIG,
            "org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule required "
                + "clientId='client' clientSecret='secret';"
        );
    }

    // These classes are instantiated reflectively by the Kafka client, which only fails in the native image.
    @ParameterizedTest
    @ValueSource(strings = {
        "org.apache.kafka.common.security.oauthbearer.DefaultJwtRetriever",
        "org.apache.kafka.common.security.oauthbearer.DefaultJwtValidator",
        "org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginCallbackHandler",
        "org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule",
        "org.apache.kafka.common.security.oauthbearer.internals.OAuthBearerRefreshingLogin",
        "org.apache.kafka.common.security.oauthbearer.internals.OAuthBearerSaslClient$OAuthBearerSaslClientFactory",
        "org.apache.kafka.common.security.oauthbearer.internals.OAuthBearerSaslClientCallbackHandler"
    })
    void shouldRegisterNoArgConstructorForNativeImage(String className) throws Exception {
        // Fail if the class is renamed or moved by a Kafka upgrade.
        Assertions.assertNotNull(Class.forName(className).getDeclaredConstructor());

        try (InputStream is = getClass().getResourceAsStream(REACHABILITY_METADATA)) {
            JsonNode reflection = new ObjectMapper().readTree(is).get("reflection");
            boolean registered = StreamSupport.stream(reflection.spliterator(), false)
                .filter(entry -> className.equals(entry.path("type").asText()))
                .flatMap(entry -> StreamSupport.stream(entry.path("methods").spliterator(), false))
                .anyMatch(method -> "<init>".equals(method.path("name").asText())
                    && method.path("parameterTypes").isEmpty());
            Assertions.assertTrue(registered, () -> "Missing reachability metadata for: " + className);
        }
    }

    private static String newAccessToken() {
        long now = Instant.now().getEpochSecond();
        return String.join(".",
            base64Url("{\"alg\":\"none\"}"),
            base64Url("{\"sub\":\"test\",\"scope\":\"test\",\"iat\":%d,\"exp\":%d}".formatted(now, now + 3600)),
            base64Url("signature"));
    }

    private static String base64Url(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
