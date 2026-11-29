

\# JPetStore 6 - Manual Functional Testing Guide



\## 1. Objective



This testing guide establishes a functional testing baseline

for JPetStore 6 and supports future software maintenance

and regression testing activities.



\## 2. Testing Environment



\- Java: JDK 21

\- Build Tool: Maven

\- Application Server: Apache Tomcat 9

\- Browser: Chrome or Firefox

\- URL: http://localhost:8080/jpetstore/



\## 3. Preconditions



\- The application has been successfully built.

\- The application server is running.

\- A valid customer account is available.



\## 4. Manual Functional Testing Checklist



| ID | Functionality | Test Procedure | Expected Result | Status |

|---|---|---|---|---|

| TC01 | Application Access | Open application URL | Homepage loads | Not Tested |

| TC02 | Browse Categories | Select a pet category | Relevant products appear | Not Tested |

| TC03 | Product Details | Select a product | Product information appears | Not Tested |

| TC04 | Product Search | Search for a valid keyword | Matching products appear | Not Tested |

| TC05 | Invalid Search | Search for a nonexistent product | No matching products appear | Not Tested |

| TC06 | Login | Enter valid credentials | User successfully signs in | Not Tested |

| TC07 | Invalid Login | Enter incorrect credentials | Authentication is rejected | Not Tested |

| TC08 | Registration | Register a new account | Account is created | Not Tested |

| TC09 | Add to Cart | Add an available item | Item appears in cart | Not Tested |

| TC10 | Update Quantity | Change item quantity | Quantity and subtotal update | Not Tested |

| TC11 | Remove Item | Remove an item from cart | Item is removed | Not Tested |

| TC12 | Checkout | Proceed with a valid cart | Checkout page appears | Not Tested |

| TC13 | Place Order | Confirm a valid test order | Order confirmation appears | Not Tested |

| TC14 | Order History | View previous orders | Previous orders are displayed | Not Tested |

| TC15 | Logout | Select sign out | User session ends | Not Tested |



\## 5. Test Result Classification



\- Pass: Actual result matches expected result.

\- Fail: Actual result differs from expected result.

\- Blocked: Testing cannot proceed.

\- Not Tested: Test case has not been executed.



\## 6. Regression Testing Guidelines



1\. Execute relevant test cases before modifying the system.

2\. Repeat the same test cases after implementing changes.

3\. Compare the results to identify regressions.

4\. Document defects using GitHub Issues.

5\. Update the checklist when new features are introduced.



\## 7. Conclusion



This checklist supports systematic functional testing

and helps maintain system reliability during future

software maintenance and evolution activities.



