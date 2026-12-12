/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.aws.reconciler;

import io.jikkou.core.config.ConfigPropertySpec;
import io.jikkou.core.extension.DefaultExtensionDescriptorFactory;
import io.jikkou.core.extension.ExtensionDescriptor;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AwsGlueSchemaCollectorDescriptorTest {

    @Test
    void shouldExposeListOptionsInExtensionDescriptor() {
        // The CLI builds 'jikkou get' options from the descriptor properties.
        ExtensionDescriptor<AwsGlueSchemaCollector> descriptor = new DefaultExtensionDescriptorFactory()
            .make(AwsGlueSchemaCollector.class, AwsGlueSchemaCollector::new);

        List<String> names = descriptor.properties().stream().map(ConfigPropertySpec::name).toList();

        Assertions.assertEquals(List.of("registryName"), names);
    }
}
