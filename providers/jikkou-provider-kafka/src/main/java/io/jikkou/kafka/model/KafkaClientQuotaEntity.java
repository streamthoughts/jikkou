/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.kafka.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.jikkou.core.annotation.Description;
import io.jikkou.core.annotation.Reflectable;
import java.beans.ConstructorProperties;
import java.util.Objects;


/**
 * The entity to which a client quota applies: a user principal, a client ID, both, or a client IP address.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Description("The entity to which a client quota applies: a user principal, a client ID, both, or a client IP address.")
@JsonPropertyOrder({
        "user",
        "clientId",
        "ip"
})
@Reflectable
public final class KafkaClientQuotaEntity {

    @JsonProperty("user")
    private final String user;
    @JsonProperty("clientId")
    private final String clientId;
    @JsonProperty("ip")
    private final String ip;

    /**
     * Creates a new {@link KafkaClientQuotaEntity} instance.
     *
     * @param clientId The client-id.
     * @param user     The user.
     */
    public KafkaClientQuotaEntity(String user, String clientId) {
        this(user, clientId, null);
    }

    /**
     * Creates a new {@link KafkaClientQuotaEntity} instance.
     *
     * @param user     The user.
     * @param clientId The client-id.
     * @param ip       The client IP address.
     * @since 1.2.0
     */
    @ConstructorProperties({
            "user",
            "clientId",
            "ip"
    })
    public KafkaClientQuotaEntity(String user, String clientId, String ip) {
        super();
        this.user = user;
        this.clientId = clientId;
        this.ip = ip;
    }

    @JsonProperty("user")
    public String getUser() {
        return user;
    }

    @JsonProperty("clientId")
    public String getClientId() {
        return clientId;
    }

    /**
     * Gets the client IP address.
     *
     * @return the IP address, or {@code null}.
     * @since 1.2.0
     */
    @JsonProperty("ip")
    public String getIp() {
        return ip;
    }

    /**
     * {@inheritDoc}
     **/
    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        KafkaClientQuotaEntity that = (KafkaClientQuotaEntity) object;
        return Objects.equals(user, that.user) && Objects.equals(clientId, that.clientId) && Objects.equals(ip, that.ip);
    }

    /**
     * {@inheritDoc}
     **/
    @Override
    public int hashCode() {
        return Objects.hash(user, clientId, ip);
    }

    /**
     * {@inheritDoc}
     **/
    @Override
    public String toString() {
        return "KafkaClientQuotaEntity[" +
                "user=" + user +
                ", clientId=" + clientId +
                ", ip=" + ip +
                ']';
    }

    public KafkaClientQuotaEntityBuilder toBuilder() {
        return new KafkaClientQuotaEntityBuilder().withUser(this.user).withClientId(this.clientId).withIp(this.ip);
    }

    public static KafkaClientQuotaEntityBuilder builder() {
        return new KafkaClientQuotaEntityBuilder();
    }

    public static class KafkaClientQuotaEntityBuilder {
        private String user;
        private String clientId;
        private String ip;

        KafkaClientQuotaEntityBuilder() {}

        public KafkaClientQuotaEntityBuilder withUser(String user) {
            this.user = user;
            return this;
        }

        public KafkaClientQuotaEntityBuilder withClientId(String clientId) {
            this.clientId = clientId;
            return this;
        }

        public KafkaClientQuotaEntityBuilder withIp(String ip) {
            this.ip = ip;
            return this;
        }

        public KafkaClientQuotaEntity build() {
            return new KafkaClientQuotaEntity(this.user, this.clientId, this.ip);
        }
    }
}
