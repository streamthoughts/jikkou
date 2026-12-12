/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.kafka.validation;

import io.jikkou.core.models.Resource;
import io.jikkou.core.validation.ValidationResult;
import io.jikkou.kafka.collections.V1KafkaTopicList;
import io.jikkou.kafka.model.KafkaClientQuotaConfigs;
import io.jikkou.kafka.model.KafkaClientQuotaEntity;
import io.jikkou.kafka.model.KafkaClientQuotaType;
import io.jikkou.kafka.models.V1KafkaClientQuota;
import io.jikkou.kafka.models.V1KafkaClientQuotaSpec;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClientQuotaValidationTest {

    private ClientQuotaValidation validation;

    @BeforeEach
    public void before() {
        validation = new ClientQuotaValidation();
    }

    @Test
    void shouldReturnErrorForNoQuotaType() {
        // Given
        var resource = V1KafkaClientQuota.builder()
                .withApiVersion(Resource.getApiVersion(V1KafkaTopicList.class))
                .withKind(Resource.getKind(V1KafkaTopicList.class))
                .build();
        // When
        ValidationResult result = validation.validate(resource);

        // Then
        Assertions.assertFalse(result.isValid());
    }

    @Test
    void shouldReturnErrorForQuotaTypeClientWithNoEntity() {
        // Given
        var resource = V1KafkaClientQuota.builder()
                .withApiVersion(Resource.getApiVersion(V1KafkaTopicList.class))
                .withKind(Resource.getKind(V1KafkaTopicList.class))
                .withSpec(V1KafkaClientQuotaSpec
                        .builder()
                        .withType(KafkaClientQuotaType.CLIENT)
                        .withEntity(KafkaClientQuotaEntity.builder().build())
                        .build())
                .build();
        // When
        ValidationResult result = validation.validate(resource);
        // Then
        Assertions.assertFalse(result.isValid());
    }

    @Test
    void shouldNotReturnErrorForQuotaTypeClientWithEntity() {
        // Given
        var resource = V1KafkaClientQuota.builder()
                .withApiVersion(Resource.getApiVersion(V1KafkaTopicList.class))
                .withKind(Resource.getKind(V1KafkaTopicList.class))
                .withSpec(V1KafkaClientQuotaSpec
                        .builder()
                        .withType(KafkaClientQuotaType.CLIENT)
                        .withEntity(KafkaClientQuotaEntity
                                .builder()
                                .withClientId("client")
                                .build()
                        )
                        .build())
                .build();
        // When
        ValidationResult result = validation.validate(resource);
        // Then
        Assertions.assertTrue(result.isValid());
    }

    @Test
    void shouldNotReturnErrorForQuotaTypeIpWithConnectionCreationRate() {
        var resource = newQuota(
                KafkaClientQuotaType.IP,
                KafkaClientQuotaEntity.builder().withIp("10.0.0.1").build(),
                KafkaClientQuotaConfigs.builder().withConnectionCreationRate(OptionalDouble.of(10)).build());
        Assertions.assertTrue(validation.validate(resource).isValid());
    }

    @Test
    void shouldNotReturnErrorForQuotaTypeIpsDefaultWithConnectionCreationRate() {
        var resource = newQuota(
                KafkaClientQuotaType.IPS_DEFAULT,
                KafkaClientQuotaEntity.builder().build(),
                KafkaClientQuotaConfigs.builder().withConnectionCreationRate(OptionalDouble.of(10)).build());
        Assertions.assertTrue(validation.validate(resource).isValid());
    }

    @Test
    void shouldReturnErrorForQuotaTypeIpWithNoIp() {
        var resource = newQuota(
                KafkaClientQuotaType.IP,
                KafkaClientQuotaEntity.builder().build(),
                KafkaClientQuotaConfigs.builder().withConnectionCreationRate(OptionalDouble.of(10)).build());
        Assertions.assertFalse(validation.validate(resource).isValid());
    }

    @Test
    void shouldReturnErrorForQuotaTypeIpWithUser() {
        var resource = newQuota(
                KafkaClientQuotaType.IP,
                KafkaClientQuotaEntity.builder().withIp("10.0.0.1").withUser("alice").build(),
                KafkaClientQuotaConfigs.builder().withConnectionCreationRate(OptionalDouble.of(10)).build());
        Assertions.assertFalse(validation.validate(resource).isValid());
    }

    @Test
    void shouldReturnErrorForQuotaTypeIpWithProducerByteRate() {
        var resource = newQuota(
                KafkaClientQuotaType.IP,
                KafkaClientQuotaEntity.builder().withIp("10.0.0.1").build(),
                KafkaClientQuotaConfigs.builder().withProducerByteRate(OptionalDouble.of(1024)).build());
        Assertions.assertFalse(validation.validate(resource).isValid());
    }

    @Test
    void shouldReturnErrorForQuotaTypeUserWithIp() {
        var resource = newQuota(
                KafkaClientQuotaType.USER,
                KafkaClientQuotaEntity.builder().withUser("alice").withIp("10.0.0.1").build(),
                KafkaClientQuotaConfigs.builder().withProducerByteRate(OptionalDouble.of(1024)).build());
        Assertions.assertFalse(validation.validate(resource).isValid());
    }

    @Test
    void shouldReturnErrorForQuotaTypeUserWithConnectionCreationRate() {
        var resource = newQuota(
                KafkaClientQuotaType.USER,
                KafkaClientQuotaEntity.builder().withUser("alice").build(),
                KafkaClientQuotaConfigs.builder().withConnectionCreationRate(OptionalDouble.of(10)).build());
        Assertions.assertFalse(validation.validate(resource).isValid());
    }

    private static V1KafkaClientQuota newQuota(KafkaClientQuotaType type,
                                               KafkaClientQuotaEntity entity,
                                               KafkaClientQuotaConfigs configs) {
        return V1KafkaClientQuota.builder()
                .withApiVersion(Resource.getApiVersion(V1KafkaClientQuota.class))
                .withKind(Resource.getKind(V1KafkaClientQuota.class))
                .withSpec(V1KafkaClientQuotaSpec
                        .builder()
                        .withType(type)
                        .withEntity(entity)
                        .withConfigs(configs)
                        .build())
                .build();
    }
}
