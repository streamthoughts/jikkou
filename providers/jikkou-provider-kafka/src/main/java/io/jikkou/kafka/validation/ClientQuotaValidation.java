/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.kafka.validation;

import io.jikkou.core.annotation.Description;
import io.jikkou.core.annotation.SupportedResource;
import io.jikkou.core.annotation.Title;
import io.jikkou.core.exceptions.ValidationException;
import io.jikkou.core.validation.Validation;
import io.jikkou.core.validation.ValidationError;
import io.jikkou.core.validation.ValidationResult;
import io.jikkou.kafka.model.KafkaClientQuotaConfigs;
import io.jikkou.kafka.model.KafkaClientQuotaEntity;
import io.jikkou.kafka.model.KafkaClientQuotaType;
import io.jikkou.kafka.models.V1KafkaClientQuota;
import io.jikkou.kafka.models.V1KafkaClientQuotaSpec;
import org.jetbrains.annotations.NotNull;

/**
 * Validation for {@link V1KafkaClientQuota}.
 */
@Title("Validate Kafka client quotas")
@Description("Validates Kafka client quota resources to ensure they are well-formed.")
@SupportedResource(type = V1KafkaClientQuota.class)
public class ClientQuotaValidation implements Validation<V1KafkaClientQuota> {

    /**
     * {@inheritDoc}
     */
    @Override
    public ValidationResult validate(@NotNull V1KafkaClientQuota resource) throws ValidationException {
        V1KafkaClientQuotaSpec spec = resource.getSpec();

        if (spec == null) {
            return ValidationResult.failure(
                    new ValidationError(getName(), resource, "spec is missing"));
        }
        if (spec.getType() == null) {
            return ValidationResult.failure(
                    new ValidationError(getName(), resource, "spec.type is missing"));
        }

        try {
            spec.getType().validate(spec.getEntity());
        } catch (Exception e) {
            return ValidationResult.failure(new ValidationError(getName(), resource, e.getMessage()));
        }

        // Kafka does not allow IP entities to be combined with user or client-id entities,
        // and only accepts connection_creation_rate for IP entities (and only for them).
        KafkaClientQuotaType type = spec.getType();
        KafkaClientQuotaEntity entity = spec.getEntity();
        KafkaClientQuotaConfigs configs = spec.getConfigs();
        if (type.isIpBased()) {
            if (entity != null && (entity.getUser() != null || entity.getClientId() != null)) {
                return failure(resource, String.format(
                        "spec.entity for type '%s' must not define 'user' or 'clientId'", type.name()));
            }
            if (configs != null && configs.hasNonIpQuotas()) {
                return failure(resource, String.format(
                        "spec.configs for type '%s' only supports 'connectionCreationRate'", type.name()));
            }
        } else {
            if (entity != null && entity.getIp() != null) {
                return failure(resource, String.format(
                        "spec.entity for type '%s' must not define 'ip' (use type 'IP' or 'IPS_DEFAULT')",
                        type.name()));
            }
            if (configs != null && configs.getConnectionCreationRate().isPresent()) {
                return failure(resource, String.format(
                        "spec.configs.connectionCreationRate is only supported for types 'IP' and 'IPS_DEFAULT'"
                                + " (got: '%s')", type.name()));
            }
        }

        return ValidationResult.success();
    }

    private ValidationResult failure(V1KafkaClientQuota resource, String message) {
        return ValidationResult.failure(new ValidationError(getName(), resource, message));
    }

}
