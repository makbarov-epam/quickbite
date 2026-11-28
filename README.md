# QuickBite

A small Java 21 and Maven example for creating restaurant orders.

## Build and run

Use JDK 21 or newer for both Maven and the application. Check `mvn -version`
to confirm which Java installation Maven uses. With SDKMAN, select Java 21
in the current terminal before building:

```sh
sdk use java 21.0.10-tem
```

In IntelliJ IDEA, also set the project SDK and the Maven runner JRE to JDK 21
or newer. If you see `class file has wrong version 65.0, should be 52.0`,
Java 8 is trying to read Java 21 bytecode; switch JDKs and run a clean build
to remove stale compiled classes.

```sh
mvn clean package
java -cp target/classes com.quickbite.QuickBiteApp
```

The application demonstrates adding menu items to an order, calculating its
total, and placing the order. Maven runs the JUnit tests during packaging;
use `mvn test` to run them separately. The tests check order totals, placement,
and restaurant menu validation.