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

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Category;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.web.controllers.CatalogController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;

/**
 * Pruebas de integración del catálogo: {@link CatalogController} → {@code CatalogService} → mappers → base de datos.
 */
@SpringJUnitConfig(IntegrationTestContext.class)
@Transactional
class CatalogIntegrationTest {

  @Autowired
  private CatalogController catalogController;

  private final ExtendedModelMap model = new ExtendedModelMap();

  @Test
  void viewCategoryLoadsAllProductsOfTheCategory() {
    catalogController.viewCategory("FISH", model);

    @SuppressWarnings("unchecked")
    List<Product> products = (List<Product>) model.get("productList");
    assertThat(products).extracting(Product::getProductId).containsExactlyInAnyOrder("FI-SW-01", "FI-SW-02", "FI-FW-01",
        "FI-FW-02");
  }

  @Test
  void viewCategoryLoadsTheCategoryName() {
    catalogController.viewCategory("DOGS", model);

    assertThat(((Category) model.get("category")).getName()).isEqualTo("Dogs");
  }

  @Test
  void viewProductLoadsTheItemsOfTheProduct() {
    catalogController.viewProduct("FI-SW-01", model);

    @SuppressWarnings("unchecked")
    List<Item> items = (List<Item>) model.get("itemList");
    assertThat(items).extracting(Item::getItemId).containsExactlyInAnyOrder("EST-1", "EST-2");
  }

  @Test
  void viewItemLoadsTheProductOfTheItem() {
    catalogController.viewItem("EST-1", model);

    assertThat(((Product) model.get("product")).getName()).isEqualTo("Angelfish");
  }

  @Test
  void searchProductsIgnoresUpperCase() {
    catalogController.searchProducts("GOLDFISH", model);

    @SuppressWarnings("unchecked")
    List<Product> products = (List<Product>) model.get("productList");
    assertThat(products).extracting(Product::getProductId).containsExactly("FI-FW-02");
  }

  @Test
  void searchProductsWithSeveralWordsReturnsTheProductsOfEachWord() {
    catalogController.searchProducts("koi goldfish", model);

    @SuppressWarnings("unchecked")
    List<Product> products = (List<Product>) model.get("productList");
    assertThat(products).extracting(Product::getProductId).containsExactlyInAnyOrder("FI-FW-01", "FI-FW-02");
  }

  @Test
  void searchProductsWithoutMatchesReturnsAnEmptyList() {
    catalogController.searchProducts("unicorn", model);

    @SuppressWarnings("unchecked")
    List<Product> products = (List<Product>) model.get("productList");
    assertThat(products).isEmpty();
  }

}
