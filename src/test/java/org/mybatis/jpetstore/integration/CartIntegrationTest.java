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

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Cart;
import org.mybatis.jpetstore.web.controllers.CartController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;

/**
 * Pruebas de integración del carrito: {@link CartController} → {@code CatalogService} → mappers → base de datos.
 * <p>
 * El precio y el stock de cada artículo salen de la base de datos (EST-1: 16,50 y 10.000 unidades).
 */
@SpringJUnitConfig(IntegrationTestContext.class)
@Transactional
class CartIntegrationTest {

  @Autowired
  private CartController cartController;

  private final ExtendedModelMap model = new ExtendedModelMap();

  private final MockHttpSession session = new MockHttpSession();

  private Cart cart() {
    return (Cart) session.getAttribute("cart");
  }

  @Test
  void addItemToCartUsesTheListPriceFromTheDatabase() {
    cartController.addItemToCart("EST-1", session, model);

    assertThat(cart().getSubTotal()).isEqualByComparingTo(new BigDecimal("16.50"));
  }

  @Test
  void addItemToCartChecksTheStockInTheDatabase() {
    cartController.addItemToCart("EST-1", session, model);

    assertThat(cart().getCartItemList().get(0).isInStock()).isTrue();
  }

  @Test
  void addingTheSameItemTwiceIncrementsItsQuantity() {
    cartController.addItemToCart("EST-1", session, model);
    cartController.addItemToCart("EST-1", session, model);

    assertThat(cart().getCartItemList().get(0).getQuantity()).isEqualTo(2);
  }

  @Test
  void addingTwoDifferentItemsAddsTwoLines() {
    cartController.addItemToCart("EST-1", session, model);
    cartController.addItemToCart("EST-2", session, model);

    assertThat(cart().getNumberOfItems()).isEqualTo(2);
  }

  @Test
  void removeItemFromCartLeavesTheCartEmpty() {
    cartController.addItemToCart("EST-1", session, model);

    cartController.removeItemFromCart("EST-1", session, model);

    assertThat(cart().getNumberOfItems()).isZero();
  }

  @Test
  void removeItemThatIsNotInTheCartShowsTheErrorView() {
    cartController.addItemToCart("EST-1", session, model);

    assertThat(cartController.removeItemFromCart("EST-2", session, model)).isEqualTo("common/Error");
  }

  @Test
  void updateCartQuantitiesRecalculatesTheSubtotal() {
    cartController.addItemToCart("EST-1", session, model);
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addParameter("EST-1", "3");

    cartController.updateCartQuantities(request, session, model);

    assertThat(cart().getSubTotal()).isEqualByComparingTo(new BigDecimal("49.50"));
  }

}
