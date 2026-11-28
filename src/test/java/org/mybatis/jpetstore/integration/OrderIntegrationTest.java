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

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Cart;
import org.mybatis.jpetstore.domain.LineItem;
import org.mybatis.jpetstore.domain.Order;
import org.mybatis.jpetstore.service.OrderService;
import org.mybatis.jpetstore.web.controllers.AccountController;
import org.mybatis.jpetstore.web.controllers.CartController;
import org.mybatis.jpetstore.web.controllers.OrderController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;

/**
 * Pruebas de integración del proceso de compra completo: {@link AccountController}, {@link CartController} y
 * {@link OrderController} → {@code OrderService} → mappers → base de datos.
 * <p>
 * Cada prueba inicia sesión con {@code j2ee}, añade dos unidades de {@code EST-1} al carrito y confirma el pedido.
 */
@SpringJUnitConfig(IntegrationTestContext.class)
@Transactional
class OrderIntegrationTest {

  private static final String ITEM_ID = "EST-1";

  @Autowired
  private AccountController accountController;

  @Autowired
  private CartController cartController;

  @Autowired
  private OrderController orderController;

  @Autowired
  private OrderService orderService;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  private final ExtendedModelMap model = new ExtendedModelMap();

  private final MockHttpSession session = new MockHttpSession();

  /** Inicia sesión, añade dos unidades de EST-1 y confirma el pedido. Devuelve el id del pedido creado. */
  private int placeOrderAsJ2ee() {
    accountController.signon("j2ee", "j2ee", session, model);
    cartController.addItemToCart(ITEM_ID, session, model);
    cartController.addItemToCart(ITEM_ID, session, model);
    orderController.newOrderForm(session, model);
    orderController.newOrder(new Order(), false, true, session, model);
    return ((Order) session.getAttribute("order")).getOrderId();
  }

  private int inventoryOf(String itemId) {
    return jdbcTemplate.queryForObject("SELECT qty FROM inventory WHERE itemid = ?", Integer.class, itemId);
  }

  private int nextOrderNumber() {
    return jdbcTemplate.queryForObject("SELECT nextid FROM sequence WHERE name = 'ordernum'", Integer.class);
  }

  @Test
  void confirmedOrderIsStoredForTheUser() {
    int ordersBefore = orderService.getOrdersByUsername("j2ee").size();

    placeOrderAsJ2ee();

    assertThat(orderService.getOrdersByUsername("j2ee")).hasSize(ordersBefore + 1);
  }

  @Test
  void confirmedOrderStoresItsLineItems() {
    int orderId = placeOrderAsJ2ee();

    assertThat(orderService.getOrder(orderId).getLineItems()).extracting(LineItem::getItemId).containsExactly(ITEM_ID);
  }

  @Test
  void confirmedOrderStoresTheQuantityOfEachLine() {
    int orderId = placeOrderAsJ2ee();

    assertThat(orderService.getOrder(orderId).getLineItems().get(0).getQuantity()).isEqualTo(2);
  }

  @Test
  void confirmedOrderDecreasesTheInventory() {
    int stockBefore = inventoryOf(ITEM_ID);

    placeOrderAsJ2ee();

    assertThat(inventoryOf(ITEM_ID)).isEqualTo(stockBefore - 2);
  }

  @Test
  void confirmedOrderTakesItsIdFromTheOrderSequence() {
    int expectedOrderId = nextOrderNumber();

    assertThat(placeOrderAsJ2ee()).isEqualTo(expectedOrderId);
  }

  @Test
  void confirmedOrderEmptiesTheCart() {
    placeOrderAsJ2ee();

    assertThat(((Cart) session.getAttribute("cart")).getNumberOfItems()).isZero();
  }

  @Test
  void userCanViewTheirOwnOrder() {
    int orderId = placeOrderAsJ2ee();

    assertThat(orderController.viewOrder(orderId, session, model)).isEqualTo("order/ViewOrder");
  }

  @Test
  void userCannotViewAnotherUsersOrder() {
    int orderId = placeOrderAsJ2ee();
    MockHttpSession otherSession = new MockHttpSession();
    accountController.signon("ACID", "ACID", otherSession, model);

    assertThat(orderController.viewOrder(orderId, otherSession, model)).isEqualTo("common/Error");
  }

  @Test
  void newOrderFormWithoutSignonRedirectsToTheSignonPage() {
    cartController.addItemToCart(ITEM_ID, session, model);

    assertThat(orderController.newOrderForm(session, model)).isEqualTo("redirect:/account");
  }

}
