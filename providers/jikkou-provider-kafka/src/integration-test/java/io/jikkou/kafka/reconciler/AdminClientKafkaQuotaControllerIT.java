/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.kafka.reconciler;

import io.jikkou.core.ReconciliationContext;
import io.jikkou.core.ReconciliationMode;
import io.jikkou.core.config.Configuration;
import io.jikkou.core.io.Jackson;
import io.jikkou.core.io.ResourceLoader;
import io.jikkou.core.io.reader.ResourceReaderFactory;
import io.jikkou.core.models.ApiChangeResultList;
import io.jikkou.core.models.ResourceList;
import io.jikkou.core.reconciler.ChangeResult;
import io.jikkou.core.selector.Selectors;
import io.jikkou.kafka.BaseExtensionProviderIT;
import io.jikkou.kafka.model.KafkaClientQuotaType;
import io.jikkou.kafka.models.V1KafkaClientQuota;
import io.jikkou.kafka.models.V1KafkaClientQuotaSpec;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.common.quota.ClientQuotaAlteration;
import org.apache.kafka.common.quota.ClientQuotaEntity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AdminClientKafkaQuotaControllerIT extends BaseExtensionProviderIT {

    private final ResourceLoader loader = new ResourceLoader(new ResourceReaderFactory(Jackson.YAML_OBJECT_MAPPER));

    @Test
    void shouldReconcileIpQuotasGivenCreateMode() {
        // GIVEN
        var resources = loader.loadFromClasspath("test-kafka-ip-quotas.yaml");
        var context = ReconciliationContext.builder().dryRun(false).build();

        // WHEN
        ApiChangeResultList result = api.reconcile(resources, ReconciliationMode.CREATE, context);

        // THEN
        Assertions.assertEquals(2, result.results().size(), "Invalid number of changes");
        Assertions.assertTrue(result.results().stream().noneMatch(ChangeResult::isFailed),
                "Changes must not fail: " + result.results());

        List<V1KafkaClientQuotaSpec> actual = listQuotaSpecs();
        V1KafkaClientQuotaSpec ip = findByType(actual, KafkaClientQuotaType.IP);
        Assertions.assertEquals("10.0.0.1", ip.getEntity().getIp());
        Assertions.assertEquals(OptionalDouble.of(10.0), ip.getConfigs().getConnectionCreationRate());

        V1KafkaClientQuotaSpec ipsDefault = findByType(actual, KafkaClientQuotaType.IPS_DEFAULT);
        Assertions.assertEquals(OptionalDouble.of(100.0), ipsDefault.getConfigs().getConnectionCreationRate());
    }

    @Test
    void shouldListQuotasGivenExistingIpQuotaCreatedOutsideJikkou() throws ExecutionException, InterruptedException {
        // GIVEN
        try (AdminClient client = AdminClient.create(clientConfig())) {
            client.alterClientQuotas(List.of(
                    new ClientQuotaAlteration(
                            new ClientQuotaEntity(Map.of(ClientQuotaEntity.IP, "10.0.0.2")),
                            List.of(new ClientQuotaAlteration.Op("connection_creation_rate", 5.0))),
                    new ClientQuotaAlteration(
                            new ClientQuotaEntity(Map.of(ClientQuotaEntity.USER, "alice")),
                            List.of(new ClientQuotaAlteration.Op("producer_byte_rate", 1024.0)))
            )).all().get();
        }

        // WHEN
        List<V1KafkaClientQuotaSpec> actual = listQuotaSpecs();

        // THEN
        Assertions.assertEquals(2, actual.size());
        Assertions.assertEquals("10.0.0.2", findByType(actual, KafkaClientQuotaType.IP).getEntity().getIp());
        Assertions.assertEquals("alice", findByType(actual, KafkaClientQuotaType.USER).getEntity().getUser());
    }

    private List<V1KafkaClientQuotaSpec> listQuotaSpecs() {
        ResourceList<V1KafkaClientQuota> resources = api
                .listResources(V1KafkaClientQuota.class, Selectors.NO_SELECTOR, Configuration.empty());
        return resources.getItems().stream().map(V1KafkaClientQuota::getSpec).toList();
    }

    private static V1KafkaClientQuotaSpec findByType(List<V1KafkaClientQuotaSpec> specs, KafkaClientQuotaType type) {
        return specs.stream()
                .filter(spec -> spec.getType() == type)
                .findFirst()
                .orElseThrow(() -> new AssertionError("No quota found for type " + type + " in " + specs));
    }
}
