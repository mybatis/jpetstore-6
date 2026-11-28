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
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.AccountService;
import org.mybatis.jpetstore.web.controllers.AccountController;
import org.mybatis.jpetstore.web.controllers.AccountController.AccountSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;

/**
 * Pruebas de integración de las cuentas: {@link AccountController} → {@code AccountService} y {@code CatalogService} →
 * mappers → base de datos.
 * <p>
 * Usa la cuenta de ejemplo {@code j2ee} (contraseña {@code j2ee}, categoría favorita {@code DOGS}).
 */
@SpringJUnitConfig(IntegrationTestContext.class)
@Transactional
class AccountIntegrationTest {

  @Autowired
  private AccountController accountController;

  @Autowired
  private AccountService accountService;

  private final ExtendedModelMap model = new ExtendedModelMap();

  private final MockHttpSession session = new MockHttpSession();

  private AccountSession accountSession() {
    return (AccountSession) session.getAttribute("accountBean");
  }

  private Account newAccount(String username) {
    Account account = new Account();
    account.setUsername(username);
    account.setPassword("secret");
    account.setEmail(username + "@example.com");
    account.setFirstName("Ana");
    account.setLastName("Pérez");
    account.setStatus("OK");
    account.setAddress1("Rúa Real 1");
    account.setAddress2("");
    account.setCity("A Coruña");
    account.setState("GA");
    account.setZip("15001");
    account.setCountry("Spain");
    account.setPhone("600000000");
    account.setLanguagePreference("english");
    account.setFavouriteCategoryId("FISH");
    return account;
  }

  @Test
  void signonWithValidCredentialsAuthenticatesTheUser() {
    accountController.signon("j2ee", "j2ee", session, model);

    assertThat(accountSession().isAuthenticated()).isTrue();
  }

  @Test
  void signonWithWrongPasswordReturnsToTheSignonForm() {
    assertThat(accountController.signon("j2ee", "wrong", session, model)).isEqualTo("account/SignonForm");
  }

  @Test
  void signonDoesNotKeepThePasswordInTheSession() {
    accountController.signon("j2ee", "j2ee", session, model);

    assertThat(accountSession().getAccount().getPassword()).isNull();
  }

  @Test
  void signonLoadsTheProductsOfTheFavouriteCategory() {
    accountController.signon("j2ee", "j2ee", session, model);

    assertThat(accountSession().getMyList()).isNotEmpty().extracting(Product::getCategoryId).containsOnly("DOGS");
  }

  @Test
  void newAccountCanSignOnWithItsPassword() {
    accountController.newAccount(newAccount("newuser"));

    assertThat(accountService.getAccount("newuser", "secret")).isNotNull();
  }

  @Test
  void editAccountStoresTheChangesInTheDatabase() {
    Account account = accountService.getAccount("j2ee");
    account.setEmail("changed@example.com");

    accountController.editAccount(account, session);

    assertThat(accountService.getAccount("j2ee").getEmail()).isEqualTo("changed@example.com");
  }

  @Test
  void editAccountRefreshesTheFavouriteListInTheSession() {
    Account account = accountService.getAccount("j2ee");
    account.setFavouriteCategoryId("CATS");

    accountController.editAccount(account, session);

    assertThat(accountSession().getMyList()).extracting(Product::getCategoryId).containsOnly("CATS");
  }

}
