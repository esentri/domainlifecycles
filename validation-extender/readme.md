## Domain Lifecycles validation

Many frameworks are based on the idea that the validation of objects always takes place
at certain phase transitions, e.g. before these objects are stored (that means somehow in the persistence layer).
There is nothing wrong with this in principle, but DLC focuses on
a strong compliance with the business rules within the domain (in the domain core).

The goal here is, that all DomainObjects follow the business rules associated with the domain or bounded context at all
times.
That means those rules should be checked as soon as the corresponding objects are ready to act in the Domain Core,
i.e. as soon as they are created (via Constructor). In the Domain Core it should never come to situations,
where DomainObjects are processed in an "invalid" state (see [DLC Byte Code Extension for Validation](#always-valid)).

### Invariants

Invariants are invariant conditions that must be met at any time during program execution.
They have to be checked therefore with the construction of the domain objects and also with any state changes.

An advantage of this procedure is, that one does not have check several times at different places in the business logic
to make sure that invariants are really met.

### Pre- and post-conditions

Besides invariants, it makes sense to check certain state transitions for their correctness.

Pre-conditions are checked before a change of state. Post-conditions after the execution of a
state change. They ensure the correctness of the previously executed operation.

### DomainAssertions

A possibility to check business rules of any kind (no matter, if they are
invariants, pre or post conditions) in imperative form.
is given in DLC by `DomainAssertions`.

The following possibilities are provided by
`io.domainlifecycles.assertion.DomainAssertions` (module `assertions`):

| DomainAssertion      | description                                                                                                                                        | available for                                                                                                                                                                                                                                                                                                                         | 
|----------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| equals               | check for equality                                                                                                                                 | primitive Java types and any kind of Java object or `java.util.Optional`                                                                                                                                                                                                                                                              |
| notEquals            | check for inequality                                                                                                                               | primitive Java types and any kind of Java object or `java.util.Optional`                                                                                                                                                                                                                                                              |
| isFalse              | checking a boolean expression or value for `false`                                                                                                 | `boolean`                                                                                                                                                                                                                                                                                                                             |
| isTrue               | checking a boolean expression or value for `true`                                                                                                  | `boolean`                                                                                                                                                                                                                                                                                                                             |
| isOneOf              | checking a Java object (or optional) whether it corresponds to one of the objects passed in a collection (equals comparison)                       | any kind of Java object or even `java.util.Optional`                                                                                                                                                                                                                                                                                  |
| hasLengthMax         | checking the maximum length of a string                                                                                                            | `java.lang.String` or `java.lang.Optional<String>` respectively                                                                                                                                                                                                                                                                       |
| hasLengthMin         | checking the minimum length of a string                                                                                                            | `java.lang.String` or `java.lang.Optional<String>` respectively                                                                                                                                                                                                                                                                       |
| hasLength            | checking the length of a string (minimum and maximum)                                                                                              | `java.lang.String` or `java.lang.Optional<String>` respectively                                                                                                                                                                                                                                                                       |
| hasSizeMax           | checking the maximum size of a collection or map or array or optional array.                                                                       | `java.util.Collection` or `java.util.Map` or array or optional array (`java.util.Optional<Object[]>`)                                                                                                                                                                                                                                 |
| hasSizeMin           | checking the minimum size of a collection or map or array or optional array.                                                                       | `java.util.Collection` or `java.util.Map` or array or optional array (`java.util.Optional<Object[]>`)                                                                                                                                                                                                                                 |
| hasSize              | checking the size of a collection or map or array or optional array (minimum and maximum).                                                         | `java.util.Collection` or `java.util.Map` or array or optional array (`java.util.Optional<Object[]>`)                                                                                                                                                                                                                                 |
| hasMaxDigits         | checking the maximum number of digits before and after the decimal point for numerical values.                                                     | `java.math.BigDecimal` or double, float, and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                                                                  |
| hasMaxDigitsInteger  | checking the maximum number of digits before the decimal point for numerical values.                                                               | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| hasMaxDigitsFraction | checking the maximum number of digits after the decimal point for numerical values.                                                                | `java.math.BigDecimal` or double, float as well as their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                                                            |
| isFuture             | checking a time specification whether it is in the future.                                                                                         | `java.time.LocalDate`, `java.time.LocalTime`, `java.time.LocalDateTime`, `java.util.Date`, `java.util.Calendar`, `java.time.Instant`, `java.time.Year`, `java.time.YearMonth`, `java.time.MonthDay`, `java.time.ZonedDateTime`, `java.time.OffsetTime`, `java.time.OffsetDateTime` or `java.util.Optional` with corresponding content |
| isFutureOrPresent    | checking a time specification whether it is in the future or corresponds to the current time.                                                      | `java.time.LocalDate`, `java.time.LocalTime`, `java.time.LocalDateTime`, `java.util.Date`, `java.util.Calendar`, `java.time.Instant`, `java.time.Year`, `java.time.YearMonth`, `java.time.MonthDay`, `java.time.ZonedDateTime`, `java.time.OffsetTime`, `java.time.OffsetDateTime` or `java.util.Optional` with corresponding content |
| isPast               | checking a time specification whether it is in the past.                                                                                           | `java.time.LocalDate`, `java.time.LocalTime`, `java.time.LocalDateTime`, `java.util.Date`, `java.util.Calendar`, `java.time.Instant`, `java.time.Year`, `java.time.YearMonth`, `java.time.MonthDay`, `java.time.ZonedDateTime`, `java.time.OffsetTime`, `java.time.OffsetDateTime` or `java.util.Optional` with corresponding content |
| isPastOrPresent      | checking a time specification whether it is in the past or corresponds to the current time.                                                        | `java.time.LocalDate`, `java.time.LocalTime`, `java.time.LocalDateTime`, `java.util.Date`, `java.util.Calendar`, `java.time.Instant`, `java.time.Year`, `java.time.YearMonth`, `java.time.MonthDay`, `java.time.ZonedDateTime`, `java.time.OffsetTime`, `java.time.OffsetDateTime` or `java.util.Optional` with corresponding content |
| isBefore             | check of a time specification whether it is before a comparison time specification (both time specifications must have the same type).             | `java.time.LocalDate`, `java.time.LocalTime`, `java.time.LocalDateTime`, `java.util.Date`, `java.util.Calendar`, `java.time.Instant`, `java.time.Year`, `java.time.YearMonth`, `java.time.MonthDay`, `java.time.ZonedDateTime`, `java.time.OffsetTime`, `java.time.OffsetDateTime` or `java.util.Optional` with corresponding content |
| isAfter              | check of a time specification whether it is after a comparison time specification (both time specifications must have the same type).              | `java.time.LocalDate`, `java.time.LocalTime`, `java.time.LocalDateTime`, `java.util.Date`, `java.util.Calendar`, `java.time.Instant`, `java.time.Year`, `java.time.YearMonth`, `java.time.MonthDay`, `java.time.ZonedDateTime`, `java.time.OffsetTime`, `java.time.OffsetDateTime` or `java.util.Optional` with corresponding content |
| isBeforeOrEqualTo    | check of a time specification whether it is before or equal to a comparison time specification (both time specifications must have the same type). | `java.time.LocalDate`, `java.time.LocalTime`, `java.time.LocalDateTime`, `java.util.Date`, `java.util.Calendar`, `java.time.Instant`, `java.time.Year`, `java.time.YearMonth`, `java.time.MonthDay`, `java.time.ZonedDateTime`, `java.time.OffsetTime`, `java.time.OffsetDateTime` or `java.util.Optional` with corresponding content |
| isAfterOrEqualTo     | checking a time specification whether it is after or equal to a comparison time specification (both time specifications must have the same type).  | `java.time.LocalDate`, `java.time.LocalTime`, `java.time.LocalDateTime`, `java.util.Date`, `java.util.Calendar`, `java.time.Instant`, `java.time.Year`, `java.time.YearMonth`, `java.time.MonthDay`, `java.time.ZonedDateTime`, `java.time.OffsetTime`, `java.time.OffsetDateTime` or `java.util.Optional` with corresponding content |
| isNotEmpty           | checking a string if it is neither empty `""` nor null or if an optional of a string is not empty.                                                 | `java.lang.String` or `java.lang.Optional<String>`                                                                                                                                                                                                                                                                                    |
| isValidEmail         | checking a string whether it corresponds to a valid email address.                                                                                 | `java.lang.String` or `java.lang.Optional<String>`                                                                                                                                                                                                                                                                                    |
| isNotBlank           | checking a string whether it contains at least one alphanumeric character.                                                                         | `java.lang.String` or `java.lang.Optional<String>`                                                                                                                                                                                                                                                                                    |
| isNotEmptyIterable   | checking a collection or a map or an array or an optional array whether they each contain at least one element.                                    | `java.util.Collection` or `java.util.Map` or array or optional array (`java.util.Optional<Object[]>`)                                                                                                                                                                                                                                 |
| isNull               | checking an object whether it is `null`.                                                                                                           | `java.lang.Object`                                                                                                                                                                                                                                                                                                                    |
| isNotNull            | checking an object if it is not `null`.                                                                                                            | `java.lang.Object`                                                                                                                                                                                                                                                                                                                    |
| isInRange            | checking a numeric value whether it is within the defined limits (limit parameters must be of the same type).                                      | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| regEx                | checking a string whether it corresponds to a regular expression.                                                                                  | `java.lang.String` or `java.lang.Optional<String>`                                                                                                                                                                                                                                                                                    |
| isGreaterThan        | checking a numerical value whether it is greater than a comparison value (comparison value must have the same type).                               | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| isLessThan           | checking a numerical value whether it is smaller than a comparison value (comparison value must have the same type).                               | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| isGreaterOrEqual     | checking a numerical value whether it is greater than or equal to a comparison value (comparison value must have the same type).                   | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| isLessOrEqual        | checking a numerical value whether it is less than or equal to a comparison value (comparison value must have the same type).                      | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| isPositive           | checking a numeric value to see if it is positive.                                                                                                 | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| isNegative           | checking a numeric value to see if it is negative.                                                                                                 | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| isPositiveOrZero     | checking a number value whether it is positive or `0`.                                                                                             | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |
| isNegativeOrZero     | checking a number value whether it is negative or `0`.                                                                                             | `java.math.BigDecimal`, `java.math.BigInteger` or double, float, long, int, byte, short and their wrapper types and `java.util.Optional` with corresponding content                                                                                                                                                                   |

ATTENTION: For all checks, where the value to be checked is passed
in an `java.lang.Optional`, the respective `DomainAssertion`
logic will only be executed if `Optional.isPresent()` is `true`.

### Java Bean Validation Support

DLC explicitly supports the features of
of [Jakarta Bean Validation Standards 2.0](https://beanvalidation.org/2.0-jsr380/):

- [supported annotations](https://beanvalidation.org/2.0-jsr380/spec/#builtinconstraints)
- [field & property validation](https://beanvalidation.org/2.0-jsr380/spec/#constraintdeclarationvalidationprocess-requirements-objectvalidation)
- [method & constructor level constraints](https://beanvalidation.org/2.0-jsr380/spec/#constraintdeclarationvalidationprocess-methodlevelconstraints)

The use of bean validation annotations is completely optional.
Alternatively, all business rules can also be expressed imperatively via `DomainAssertions`!

ATTENTION:

- Basic requirement for the use of Java Bean Validations, is that a Bean Validation implementation is provided.
  I.e. an implementation library like e.g. Hibernate Validator must be included at runtime. Otherwise the corresponding
  constraint
  checks will not be performed and only a log warning will be issued!
- The use of `@Valid` (
  see [GraphValidation](https://beanvalidation.org/2.0-jsr380/spec/#constraintdeclarationvalidationprocess-validationroutine-graphvalidation))
  is not needed, since DLC always performs a validation of the complete object graph for all DomainTypes.
  validation of the complete object graph!
- Without using the [DLC Byte Code Extension for Validation](#always-valid),
  the developer must take care to start bean validation annotation evaluation (e.g. by
  calling `BeanValidations.validate(thisObject);`).
  He also needs to take care that `validate()` is called at appropriate places.

```Java
...
@Override
public void validate() {
        BeanValidations.validate(this); // only needed, if BeansValidations are used without the DLC ValidationExtender
        long numberOfCurrenciesUsed = positions
        .stream()
        .map(p -> p.getUnitPrice().getCurrency())
        .distinct()
        .count();
        DomainAssertions.equals(
        numberOfCurrenciesUsed,
        1,
        "All items in an order must have a 'unitPrice' in the same currency."
        );
}
        ...
```

#### Example: Field level Bean Validation Annotations to implement invariants

```Java
public class Order extends AggregateRootBase<OrderNumber> {

  @NotNull
  private final OrderNumber orderNumber;

  private Optional<@Size(max = 255) String> commentCustomer;

  private Optional<LocalDate> desiredDeliveryDate;

  @NotNull
  private CustomerNumber customerNumber;

  @NotNull
  private OrderStatus status;
  private List<ActionCode> actionCodes;

  @NotEmpty
  private List<OrderPosition> positions;

  @NotNull
  private DeliveryAddress deliveryAddress;
    
    ...
}
```

### Basis for automagic 'always-valid' - the interface 'Validatable`

The interface `io.domainlifecycles.domain.types.Validatable` defines a
method `validate()`. This method can be used in every `DomainObject`
(= any `Entity`, any `ValueObject`) to validate invariants via`DomainAssertion`.

With enabled `always-valid` strategy (see below),
DLC will call `validate()` at appropriate times (e.g. after construction of DomainObjects)
and thus ensures the implemented invariants. Then developers don't have to take care of that.

<a name="always-valid"></a>

### Always Valid

This feature uses [ByteBuddy](https://bytebuddy.net/#/) to extend methods and the
constructor of validatable domain classes (implementing `io.domainlifecycles.domain.types.Validatable`) at runtime.
A developer must substantially less effort to decide, at which
the state of the program a domain object is generated/manipulated
and if that action requires a validation call.

The bytecode extension extends all DomainObjects that implement Validatable
(AggregateRoot, Entity, ValueObject, DomainCommand, DomainEvent, Identity).
The following places are extended:

- Any constructor: `validate();` (as well as `BeanValidations.validate(this);`) is inserted at the end of each
  constructor.
- Any method that does not follow the getter convention (getter =
  method name starts with `get...` (boolean `is...`), without parameters, but with a return value): `validate()` (
  and `BeanValidations.validate(this);`) is inserted at the end of the affected methods,
  before returning a potential return value
- Any method being annotated with either `io.domainlifecycles.validation.extend.Query`
  or with `io.domainlifecycles.validation.extend.ExcludeValidation` will be
  excluded from the ByteCode extension

Example of a class with ByteCode extension enabled. The places where the
ByteCode extension intervenes are marked in the code:

```Java
public class Order extends AggregateRootBase<OrderNumber> {

  @NotNull
  private final OrderNumber orderNumber;
  private Optional<@Size(max = 255) String> commentCustomer;

  private Optional<LocalDate> desiredDeliveryDate;

  @NotNull
  private CustomerNumber customerNumber;

  @NotNull
  private OrderStatus status;
  private List<ActionCode> actionCodes;

  @NotEmpty
  private List<OrderPosition> positions;

  @NotNull
  private DeliveryAddress deliveryAddress;

  @Builder
  public Order(OrderNumber orderNumber,
               List<OrderPosition> positions,
               DeliveryAddress deliveryAddress,
               CustomerNumber customerNumber,
               OrderStatus status,
               List<ActionCode> actionCodes,
               String commentCustomer,
               LocalDate desiredDeliveryDate,
               long concurrencyVersion
  ) {
    super(concurrencyVersion);
    this.orderNumber = orderNumber;
    this.commentCustomer = Optional.ofNullable(commentCustomer);
    this.customerNumber = customerNumber;
    this.status = status;
    this.actionsCodes = (actionsCodes == null ? new ArrayList<>() : new ArrayList<>(actionsCodes));
    this.positions = positions;
    this.deliveryAddress = deliveryAddress;
    this.desiredDeliveryDate = Optional.ofNullable(desiredDeliveryDate);
    //BeanValidations.validate(this); --> inserted by byte code extension.
    //validate(); --> inserted by byte code extension.
  }

  @Override
  public void validate() {
    long numberOfCurrenciesUsed = positions
            .stream()
            .map(p -> p.getUnitPrice().getCurrency())
            .distinct()
            .count();
    DomainAssertions.equals(
            numberOfCurrenciesUsed,
            1,
            "All items in an order must have a 'unitPrice' in the same currency."
    );
  }

  public price getTotalPrice() {
    BigDecimal sum = positions
            .stream()
            .map(p -> p.getUnitPrice().getAmount())
            .reduce(BigDecimal::add)
            .get();
    return price
            .builder()
            .amount(sum)
            .currency(positions.get(0).getUnitPrice().getCurrency())
            .build();
  }

  public void setCommentOrderer(String commentOrderer) {
    this.commentOrderer = Optional.ofNullable(commentOrderer);
    //BeanValidations.validate(this); --> inserted by byte code extension.
    //validate(); --> inserted by byte code extension.
  }

  public void setDesiredDeliveryDate(LocalDate desiredDeliveryDate) {
    DomainAssertions.equals(status.getStatusCode(), StatusCode.INPUT, "The 'desiredDeliveryDate' can only be changed in the OrderStatus with statusCode 'INPUT' yet!");
    this.desiredDeliveryDate = Optional.ofNullable(desiredDeliveryDate);
    //BeanValidations.validate(this); --> inserted by byte code extension.
    //validate(); --> inserted by byte code extension.
  }

  public OrderNumber getOrderNumber() {
    return orderNumber;
  }

  public Optional<String> getCommentCustomer() {
    return commentCustomer;
  }

  ...

  @Query //--> no byte code extension of this method
  private Optional<OrderPosition> findOrderPosition(OrderPositionId orderPositionId) {
    var orderPositionOptional = positions
            .stream()
            .filter(p -> p.getId().equals(orderPositionId))
            .findFirst();
    return orderPositionOptional;
  }
}
```

ATTENTION:

- Not shown in this example is, that the byte code extension also automatically takes care
  of Bean Validation annotated return values or annotated method parameters

#### Activation of the byte code extension

The byte code extension is activated by Java call and should be done as soon as
possible after application start. It is deactivated by default:

- The activation is done via `ValidationDomainClassExtender.extend(String... basePackages);`
- As parameters one or more base packages are passed, which contain the classes
  to be extended - usually the same packages as the Domain Mirror base packages
  (`dlcMirrorBasePackages`). A package matches if its name starts with one of the given
  strings, so sub-packages are included (and also packages like `io.domainlifecycles.demo2`
  for `io.domainlifecycles.demo`). Only concrete classes implementing `Validatable` are extended.

Example: Activation in a Spring application

```java
@SpringBootApplication
@Slf4j
public class DemoApplication {

    public static void main(String[] args) {
        new SpringApplicationBuilder(DemoApplication.class).run(args);
    }

    @PostConstruct
    public void postConstruct(){
        ValidationDomainClassExtender.extend("io.domainlifecycles.demo");
    }
}
```

ATTENTION:

- Classes that are already loaded at activation time are extended by retransformation; classes
  loaded later are extended when they are loaded. The log output `<class> extended validate call!`
  lists only the classes already loaded at activation time.
- Up to version 3.5.0, a domain class could stay unextended silently if it was loaded for the first
  time *during* the activation (e.g. a value object only referenced by an already loaded command).
  With these versions, activate the extension before any domain class is loaded: as first statement
  in `main` (before `SpringApplication.run`) and in tests as described below.
- The activation is effective only once per JVM. Further calls are ignored
  (log: `DLCDomainExtensions already processed!`), also if they pass other packages.
- `validate()` is called **before** the Bean Validation (`BeanValidations.validate(this)`).
  Cross-field checks in `validate()` must therefore be null-safe for fields annotated with
  `@NotNull` - otherwise a missing value ends in a `NullPointerException` instead of the
  `DomainAssertionException` of the Bean Validation.

#### Activation in tests

Plain unit tests have no Spring context, so the `@PostConstruct` activation does not run there -
whether the validation is active would depend on whether a Spring test ran before in the same JVM.
Activate the extension once per test JVM, before any test is executed, with a JUnit Platform
`LauncherSessionListener`:

```java
public class ValidationExtenderLauncherSessionListener implements LauncherSessionListener {

    @Override
    public void launcherSessionOpened(LauncherSession session) {
        ValidationDomainClassExtender.extend("io.domainlifecycles.demo");
    }
}
```

Register it in `src/test/resources/META-INF/services/org.junit.platform.launcher.LauncherSessionListener`:

```
io.domainlifecycles.demo.ValidationExtenderLauncherSessionListener
```

- `org.junit.platform:junit-platform-launcher` is needed on the test compile classpath
  (Gradle `testImplementation`).
- The additional call via `@PostConstruct` in Spring tests is ignored (see above).
- Calling `extend(...)` in `@BeforeAll` of single test classes is not sufficient: only the first call
  per JVM is effective, so the result depends on which test classes run.
- Byte Buddy attaches an agent at runtime. On JDK 21+ the JVM option `-XX:+EnableDynamicAgentLoading`
  suppresses the corresponding warning.

### Validations without byte code extension

Alternatively to the use of byte code extensions there is the possibility that
that the developer inserts all validation calls independently, that causes more effort,
but allows a more fine-grained control.

In this case, the previous example could look like this:

```Java
public class Order extends AggregateRootBase<OrderNumber> {

    @NotNull
    private final OrderNumber orderNumber;
    private Optional<@Size(max = 255) String> commentCustomer;

    private Optional<LocalDate> desiredDeliveryDate;

    @NotNull
    private CustomerNumber customerNumber;

    @NotNull
    private OrderStatus status;
    private List<ActionCode> actionCodes;

    @NotEmpty
    private List<OrderPosition> positions;

    @NotNull
    private DeliveryAddress deliveryAddress;

    @Builder
    public Order(OrderNumber orderNumber,
                 List<OrderPosition> positions,
                 DeliveryAddress deliveryAddress,
                 CustomerNumber customerNumber,
                 OrderStatus status,
                 List<ActionCode> actionCodes,
                 String commentCustomer,
                 LocalDate desiredDeliveryDate,
                 long concurrencyVersion
    ) {
        super(concurrencyVersion);
        this.orderNumber = orderNumber;
        this.commentCustomer = Optional.ofNullable(commentCustomer);
        this.customerNumber = customerNumber;
        this.status = status;
        this.actionsCodes = (actionsCodes == null ? new ArrayList<>() : new ArrayList<>(actionsCodes));
        this.positions = positions;
        this.deliveryAddress = deliveryAddress;
        this.desiredDeliveryDate = Optional.ofNullable(desiredDeliveryDate);
        BeanValidations.validate(this); //--> manually inserted by developer
        validate(); //--> manually inserted by developer
    }

    @Override
    public void validate() {
        long numberOfCurrenciesUsed = positions
            .stream()
            .map(p -> p.getUnitPrice().getCurrency())
            .distinct()
            .count();
        DomainAssertions.equals(
            numberOfCurrenciesUsed,
            1,
            "All items in an order must have a 'unitPrice' in the same currency."
        );
    }

    public price getTotalPrice() {
        BigDecimal sum = positions
            .stream()
            .map(p -> p.getUnitPrice().getAmount())
            .reduce(BigDecimal::add)
            .get();
        return price
            .builder()
            .amount(sum)
            .currency(positions.get(0).getUnitPrice().getCurrency())
            .build();
    }

    public void setCommentOrderer(String commentOrderer) {
        this.commentOrderer = Optional.ofNullable(commentOrderer);
        BeanValidations.validate(this); //--> manually inserted by developer
    }

    public void setDesiredDeliveryDate(LocalDate desiredDeliveryDate) {
        DomainAssertions.equals(status.getStatusCode(), StatusCode.INPUT,
            "The 'desiredDeliveryDate' can only be changed in the OrderStatus with statusCode 'INPUT' yet!");
        this.desiredDeliveryDate = Optional.ofNullable(desiredDeliveryDate);
        //no call of validations needs to added, as the desiredDeliveryDate is not involved in
        //validation rules implemented in validate() or any Bean Validation annotations
    }

    public OrderNumber getOrderNumber() {
        return orderNumber;
    }

    public Optional<String> getCommentCustomer() {
        return commentCustomer;
    }

  ...

    // @Query  annotation not needed without activated byte code extension 
    private Optional<OrderPosition> findOrderPosition(OrderPositionId orderPositionId) {
        var orderPositionOptional = positions
            .stream()
            .filter(p -> p.getId().equals(orderPositionId))
            .findFirst();
        return orderPositionOptional;
    }
}
```




