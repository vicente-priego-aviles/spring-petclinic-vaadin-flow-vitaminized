/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package org.springframework.samples.petclinic.backend.appointment;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration class for the appointment scheduling module.
 * 
 * <p>This configuration class exists to register {@link AppointmentProperties} as a Spring bean
 * using the {@link EnableConfigurationProperties} annotation. This approach is preferred over
 * annotating {@code AppointmentProperties} directly with {@code @Component} for the following
 * reasons:</p>
 * 
 * <h3>Why not use @Component on AppointmentProperties?</h3>
 * <ul>
 *   <li><strong>Spring Boot 3.x best practice:</strong> The Spring Boot documentation recommends
 *       using {@code @EnableConfigurationProperties} or {@code @ConfigurationPropertiesScan}
 *       instead of {@code @Component} for configuration properties classes.</li>
 *   <li><strong>Test slice compatibility:</strong> When using {@code @DataJpaTest} or other
 *       slice tests, only specific beans are loaded (e.g., {@code @Service} beans). A
 *       {@code @Component}-annotated properties class would not be loaded in these contexts,
 *       causing {@code NoSuchBeanDefinitionException} errors when services depend on it.</li>
 *   <li><strong>Separation of concerns:</strong> Configuration properties classes should be
 *       plain POJOs focused on holding configuration values, not Spring-managed components.</li>
 * </ul>
 * 
 * <h3>Why use a dedicated configuration class?</h3>
 * <p>By placing this configuration in the appointment package rather than on the main
 * {@code PetClinicApplication} class, we achieve:</p>
 * <ul>
 *   <li><strong>Module cohesion:</strong> All appointment-related configuration stays within
 *       the appointment package, making the codebase easier to navigate and maintain.</li>
 *   <li><strong>Clean main class:</strong> The main application class remains focused on
 *       application-level concerns without being cluttered with module-specific bean
 *       registrations.</li>
 *   <li><strong>Automatic discovery:</strong> Since this class is under the base package
 *       scanned by {@code @SpringBootApplication}, it will be automatically picked up by
 *       both the main application and test contexts.</li>
 * </ul>
 * 
 * @author PetClinic Contributors
 * @see AppointmentProperties
 * @see AppointmentService
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AppointmentProperties.class)
public class AppointmentConfig {
    // This class intentionally has no methods.
    // Its sole purpose is to enable AppointmentProperties as a Spring bean
    // through the @EnableConfigurationProperties annotation.
}
