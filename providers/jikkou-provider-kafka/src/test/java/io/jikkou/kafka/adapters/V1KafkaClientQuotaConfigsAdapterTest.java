/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.kafka.adapters;

import io.jikkou.kafka.model.KafkaClientQuotaConfigs;
import java.util.Map;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class V1KafkaClientQuotaConfigsAdapterTest {

    @Test
    void shouldConvertConnectionCreationRateToKafkaConfig() {
        KafkaClientQuotaConfigs configs = KafkaClientQuotaConfigs.builder()
                .withConnectionCreationRate(OptionalDouble.of(10.0))
                .build();

        Map<String, Double> result = V1KafkaClientQuotaConfigsAdapter.toClientQuotaConfigs(configs);

        Assertions.assertEquals(Map.of("connection_creation_rate", 10.0), result);
    }

    @Test
    void shouldConvertKafkaConfigToConnectionCreationRate() {
        KafkaClientQuotaConfigs result = V1KafkaClientQuotaConfigsAdapter.toClientQuotaConfigs(
                Map.of("connection_creation_rate", 10.0));

        Assertions.assertEquals(OptionalDouble.of(10.0), result.getConnectionCreationRate());
        Assertions.assertEquals(OptionalDouble.empty(), result.getProducerByteRate());
    }
}
