---
title: "Configuration"
linkTitle: "Configuration"
weight: 2
description: >
  Learn how to configure the extensions for Apache Kafka.
aliases:
  - /docs/providers/kafka/configuration/
---

{{% pageinfo %}}
Here, you will find the list of resources supported for Apache Kafka.
{{% /pageinfo %}}

## Configuration

The Apache Kafka extension is built on top of the Kafka Admin Client. You can configure the properties to be passed to
kafka client through the Jikkou client configuration property `jikkou.provider.kafka`.

**Example:**

```hocon
jikkou {
  provider.kafka {
    enabled = true
    type = io.jikkou.kafka.KafkaExtensionProvider
    config = {
      client {
        bootstrap.servers = "localhost:9092"
        security.protocol = "SSL"
        ssl.keystore.location = "/tmp/client.keystore.p12"
        ssl.keystore.password = "password"
        ssl.keystore.type = "PKCS12"
        ssl.truststore.location = "/tmp/client.truststore.jks"
        ssl.truststore.password = "password"
        ssl.key.password = "password"
      }
    }
  }
}
```

In addition, the extension support configuration settings to wait for at least a minimal number of brokers before
processing.

```hocon
jikkou {
  provider.kafka {
    enabled = true
    type = io.jikkou.kafka.KafkaExtensionProvider
    config = {
      brokers {
        # If 'True' 
        waitForEnabled = true
        waitForEnabled = ${?JIKKOU_KAFKA_BROKERS_WAIT_FOR_ENABLED}
        # The minimal number of brokers that should be alive for the CLI stops waiting.
        waitForMinAvailable = 1
        waitForMinAvailable = ${?JIKKOU_KAFKA_BROKERS_WAIT_FOR_MIN_AVAILABLE}
        # The amount of time to wait before verifying that brokers are available.
        waitForRetryBackoffMs = 1000
        waitForRetryBackoffMs = ${?JIKKOU_KAFKA_BROKERS_WAIT_FOR_RETRY_BACKOFF_MS}
        # Wait until brokers are available or this timeout is reached.
        waitForTimeoutMs = 60000
        waitForTimeoutMs = ${?JIKKOU_KAFKA_BROKERS_WAIT_FOR_TIMEOUT_MS}
      }
    }
  }
}
```

### SASL/OAUTHBEARER

The Kafka client can fetch its access token from an OAuth 2.0 token endpoint using the client credentials grant:

```hocon
jikkou {
  provider.kafka {
    enabled = true
    type = io.jikkou.kafka.KafkaExtensionProvider
    config = {
      client {
        bootstrap.servers = "localhost:9093"
        security.protocol = "SASL_SSL"
        sasl.mechanism = "OAUTHBEARER"
        sasl.login.callback.handler.class = "org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginCallbackHandler"
        sasl.oauthbearer.token.endpoint.url = "https://idp.example.com/oauth2/token"
        sasl.jaas.config = "org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule required clientId='my-client' clientSecret='my-secret' scope='my-scope';"
      }
    }
  }
}
```

{{% alert title="Note" color="info" %}}
Kafka only accesses the OAuth endpoints listed in the `org.apache.kafka.sasl.oauthbearer.allowed.urls` JVM system
property. Jikkou automatically adds the configured `sasl.oauthbearer.token.endpoint.url` to it, so there is nothing else
to configure. As this property is JVM-wide, do not let untrusted users define the provider configuration.
{{% /alert %}}
