/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.jpetstore.integration;

import org.mybatis.jpetstore.mapper.MapperTestContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Contexto de Spring para las pruebas de integración.
 * <p>
 * Usa los controladores, servicios y mappers reales sobre la base de datos HSQLDB embebida (con los datos de ejemplo de
 * JPetStore). No hay ningún mock: cada prueba recorre controlador → servicio → mapper → base de datos.
 */
@Configuration
@Import(MapperTestContext.class)
@ComponentScan({ "org.mybatis.jpetstore.service", "org.mybatis.jpetstore.web.controllers" })
@EnableTransactionManagement
public class IntegrationTestContext {
}
