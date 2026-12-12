/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.kafka.model;

import io.jikkou.core.exceptions.JikkouRuntimeException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class V1KafkaClientQuotaTypeTest {

    @Test
    void should_throw_exception_given_invalid_quota_type_user() {
        Assertions.assertThrows(JikkouRuntimeException.class, () -> {
            KafkaClientQuotaType.USER.validate(new KafkaClientQuotaEntity(null, null));
        });
    }

    @Test
    void should_throw_exception_given_invalid_quota_type_client() {
        Assertions.assertThrows(JikkouRuntimeException.class, () -> {
            KafkaClientQuotaType.CLIENT.validate(new KafkaClientQuotaEntity(null, null));
        });
    }

    @Test
    void should_throw_exception_given_invalid_quota_type_user_client() {
        Assertions.assertThrows(JikkouRuntimeException.class, () -> {
            KafkaClientQuotaType.USER_CLIENT.validate(new KafkaClientQuotaEntity(null, null));
        });
    }

    @Test
    void should_return_type_given_client_default() {
        final KafkaClientQuotaType result = KafkaClientQuotaType.from(new HashMap<>() {{
            put("client-id", null);
        }});
        Assertions.assertEquals(KafkaClientQuotaType.CLIENTS_DEFAULT, result);
    }

    @Test
    void should_return_type_given_client_id() {
        final KafkaClientQuotaType result = KafkaClientQuotaType.from(new HashMap<>() {{
            put("client-id", "test");
        }});
        Assertions.assertEquals(KafkaClientQuotaType.CLIENT, result);
    }

    @Test
    void should_return_type_given_user_default() {
        final KafkaClientQuotaType result = KafkaClientQuotaType.from(new HashMap<>() {{
            put("user", null);
        }});
        Assertions.assertEquals(KafkaClientQuotaType.USERS_DEFAULT, result);
    }

    @Test
    void should_return_type_given_user() {
        final KafkaClientQuotaType result = KafkaClientQuotaType.from(new HashMap<>() {{
            put("user", "test");
        }});
        Assertions.assertEquals(KafkaClientQuotaType.USER, result);
    }

    @Test
    void shouldThrowExceptionGivenInvalidQuotaTypeIp() {
        Assertions.assertThrows(JikkouRuntimeException.class, () ->
                KafkaClientQuotaType.IP.validate(KafkaClientQuotaEntity.builder().build()));
    }

    @Test
    void shouldThrowExceptionGivenEmptyIpForQuotaTypeIp() {
        Assertions.assertThrows(JikkouRuntimeException.class, () ->
                KafkaClientQuotaType.IP.validate(KafkaClientQuotaEntity.builder().withIp("").build()));
    }

    @Test
    void shouldThrowExceptionGivenBlankIpForQuotaTypeIp() {
        Assertions.assertThrows(JikkouRuntimeException.class, () ->
                KafkaClientQuotaType.IP.validate(KafkaClientQuotaEntity.builder().withIp("  ").build()));
    }

    @Test
    void shouldNotThrowExceptionGivenValidQuotaTypeIp() {
        Assertions.assertDoesNotThrow(() ->
                KafkaClientQuotaType.IP.validate(KafkaClientQuotaEntity.builder().withIp("10.0.0.1").build()));
    }

    @Test
    void shouldReturnTypeIpGivenIpEntity() {
        final KafkaClientQuotaType result = KafkaClientQuotaType.from(new HashMap<>() {{
            put("ip", "10.0.0.1");
        }});
        Assertions.assertEquals(KafkaClientQuotaType.IP, result);
    }

    @Test
    void shouldReturnTypeIpsDefaultGivenDefaultIpEntity() {
        final KafkaClientQuotaType result = KafkaClientQuotaType.from(new HashMap<>() {{
            put("ip", null);
        }});
        Assertions.assertEquals(KafkaClientQuotaType.IPS_DEFAULT, result);
    }

    @Test
    void shouldConvertIpEntityToEntities() {
        var entity = KafkaClientQuotaEntity.builder().withIp("10.0.0.1").build();
        Assertions.assertEquals(Map.of("ip", "10.0.0.1"), KafkaClientQuotaType.IP.toEntities(entity));
        Assertions.assertEquals(Map.of("ip", KafkaClientQuotaType.DEFAULT_ENTITY),
                KafkaClientQuotaType.IPS_DEFAULT.toEntities(entity));
    }
}
