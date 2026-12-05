# Store Management - GraphQL Demo

A very basic Store Management backend exposed through a **GraphQL API**.

**Stack:** Java 17, Spring Boot 3.3, Netflix DGS (GraphQL), Spring Data JPA, MySQL 8

**What it covers:** categories, products (with stock), customers, orders (stock is reduced when an order is placed and restored when it is cancelled), and a small store stats query.

## 1. Prerequisites
- JDK 17+
- Maven 3.9+ (or IntelliJ's bundled Maven)
- MySQL 8 running on `localhost:3306`

Quick MySQL with Docker (optional):
```bash
docker compose up -d
```

## 2. Configure the database
Defaults in `src/main/resources/application.properties`: user `root`, password `root`, database `store_db` (created automatically).
Override without editing files:
```bash
export DB_USERNAME=myuser
export DB_PASSWORD=mypass
# export DB_URL="jdbc:mysql://localhost:3306/store_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
```

## 3. Run
```bash
mvn spring-boot:run
```
In IntelliJ: open the folder as a Maven project, enable Lombok annotation processing if asked, then run `StoreManagementApplication`.

Tables are created automatically and sample data (3 categories, 5 products, 2 customers) is inserted on first start.

- GraphQL endpoint: `POST http://localhost:8080/graphql`
- GraphiQL UI (test in the browser): http://localhost:8080/graphiql

## 4. Try it (paste into GraphiQL)

**List products with category**
```graphql
query {
  products {
    id
    name
    sku
    price
    stockQuantity
    category { name }
  }
}
```

**Search / filter**
```graphql
query {
  products(categoryId: 1, search: "rice") { id name price }
}
```

**Categories with their products (nested resolver)**
```graphql
query {
  categories { id name products { name stockQuantity } }
}
```

**Low stock alert**
```graphql
query { lowStockProducts(threshold: 5) { name stockQuantity } }
```

**Add a product**
```graphql
mutation {
  createProduct(input: {
    name: "Wireless Mouse", sku: "ELE-002", description: "2.4GHz mouse",
    price: 649.0, stockQuantity: 15, categoryId: 3
  }) { id name price category { name } }
}
```

**Add stock / remove stock**
```graphql
mutation { adjustStock(productId: 2, delta: 20) { name stockQuantity } }
```

**Create a customer**
```graphql
mutation {
  createCustomer(input: { name: "Meena Iyer", email: "meena@example.com", phone: "9000000001", address: "7 Park St" }) {
    id name email
  }
}
```

**Place an order (reduces stock)**
```graphql
mutation {
  placeOrder(input: {
    customerId: 1
    items: [ { productId: 1, quantity: 2 }, { productId: 3, quantity: 5 } ]
  }) {
    id
    status
    total
    customer { name }
    items { product { name } quantity unitPrice lineTotal }
  }
}
```

**Complete or cancel an order (cancel restores stock)**
```graphql
mutation { updateOrderStatus(id: 1, status: COMPLETED) { id status } }
mutation { updateOrderStatus(id: 1, status: CANCELLED) { id status } }
```

**Orders by status & dashboard numbers**
```graphql
query { orders(status: PENDING) { id total customer { name } } }
query { storeStats { totalProducts totalCustomers totalOrders lowStockProducts totalRevenue } }
```

### Using curl / Postman
```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ products { id name price stockQuantity } }"}'
```
In Postman: new request -> method POST -> URL `http://localhost:8080/graphql` -> Body -> **GraphQL** -> paste the query.

## 5. Project layout
```
src/main/java/com/example/store
 |- StoreManagementApplication.java
 |- entity/         Category, Product, Customer, CustomerOrder (GraphQL "Order"), OrderItem, OrderStatus
 |- repository/     Spring Data JPA repositories
 |- input/          Classes that GraphQL input types map to
 |- datafetcher/    DGS resolvers (@DgsQuery / @DgsMutation / @DgsData)
 |- service/        OrderService (transactional order + stock logic)
 `- config/         DataSeeder (sample data)
src/main/resources
 |- schema/store.graphqls   GraphQL schema (schema-first)
 `- application.properties
```

## 6. Notes
- Schema-first: edit `schema/store.graphqls`, then add a matching method with `@DgsQuery` / `@DgsMutation` (method name = field name).
- Errors such as "Insufficient stock" or "Product not found" come back in the standard GraphQL `errors` array (typed `BAD_REQUEST` / `NOT_FOUND`).
- This is a demo: no authentication, no pagination, and `ddl-auto=update` is used for convenience.
