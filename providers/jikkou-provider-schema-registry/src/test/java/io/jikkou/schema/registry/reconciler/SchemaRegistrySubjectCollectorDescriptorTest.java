/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright (c) The original authors
 *
 * Licensed under the Apache Software License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package io.jikkou.schema.registry.reconciler;

import io.jikkou.core.config.ConfigPropertySpec;
import io.jikkou.core.extension.DefaultExtensionDescriptorFactory;
import io.jikkou.core.extension.ExtensionDescriptor;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SchemaRegistrySubjectCollectorDescriptorTest {

    @Test
    void shouldExposeListOptionsInExtensionDescriptor() {
        // The CLI builds 'jikkou get' options from the descriptor properties.
        ExtensionDescriptor<SchemaRegistrySubjectCollector> descriptor = new DefaultExtensionDescriptorFactory()
            .make(SchemaRegistrySubjectCollector.class, SchemaRegistrySubjectCollector::new);

        List<String> names = descriptor.properties().stream().map(ConfigPropertySpec::name).toList();

        Assertions.assertEquals(List.of("default-to-global-compatibility-level"), names);
    }
}
