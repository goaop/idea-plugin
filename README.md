# 🔮 Go! AOP for PhpStorm

> **Declarative behaviors for PHP, with full IDE support.** See every behavior where it runs, write matching rules
> with completion and instant checks, and catch Go! AOP 4.0 mistakes before your application ever loads a class.

[![Version](https://img.shields.io/jetbrains/plugin/v/com.aopphp.go.framework.svg)](https://plugins.jetbrains.com/plugin/7785)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/com.aopphp.go.framework.svg)](https://plugins.jetbrains.com/plugin/7785)
[![Build](https://github.com/goaop/idea-plugin/actions/workflows/build.yml/badge.svg)](https://github.com/goaop/idea-plugin/actions/workflows/build.yml)
[![GitHub release](https://img.shields.io/github/release/goaop/idea-plugin.svg)](https://github.com/goaop/idea-plugin/releases/latest)
[![License](https://img.shields.io/github/license/goaop/idea-plugin.svg)](https://github.com/goaop/idea-plugin)
[![Go! AOP 4.0](https://img.shields.io/badge/Go!%20AOP-4.0-8892BF.svg?logo=php&logoColor=white)](https://github.com/goaop/framework)

<!-- Plugin description -->
**Keep your business logic clean. Make your methods powerful.** [Go! AOP](https://aopphp.com) attaches reusable
behaviors (logging, caching, transactions, authorization, audit and more) to any method of your PHP application,
as **dynamic middleware**, without changing your original code. You write a behavior once and say where it applies
with an attribute or a matching rule.

This plugin brings those behaviors into PhpStorm. Matching rules get a real language with highlighting, completion
and error checks, gutter icons show which behavior runs where, and inspections catch what the Go! AOP 4.0 loader
would reject, while you type.

### ✨ Features

- 🧭 **See every behavior where it runs.** Gutter icons link a behavior to every method, property and class it is
  attached to, and back from your code to every behavior attached to it. Class extensions (`#[DeclareParents]`) and
  object-creation rules (`initialization()`) navigate to the classes they select.
- 🎯 **Matching rules as a real language.** A complete lexer, parser and PSI for the Go! AOP pointcut language, with
  the whole 4.0 syntax: modifier groups (`final public|protected`), `readonly`, `private(set)` and `protected(set)`,
  union, intersection and nullable return types, `matchReturningByReference()` and named rules of other behavior
  classes. Syntax errors show up as you type.
- ⚡ **Smart completion.** Keywords, modifiers, PHP class and member names, attributes and `$this->` named rules,
  offered exactly where they are valid, as you type.
- 💉 **Right inside your attributes.** The matching rule of every `Go\Lang\Attribute` (`#[Before]`, `#[After]`,
  `#[AfterThrowing]`, `#[Around]`, `#[Pointcut]`, `#[DeclareParents]`) and of `PointcutBuilder` calls gets full
  language support in your PHP file. The navigation bar shows the rule by the attribute that holds it.
- 🛡️ **Mistakes caught before runtime.** Inspections flag behavior methods that are not public (quick-fix: make
  public), methods with two behavior attributes and methods returning by reference that a behavior is attached to.
  In `@execution`, `@access` and `@within` rules, classes that are missing, are not PHP attributes or do not fit the
  target are flagged too.
- 🚀 **Go! AOP 4.0 upgrade assistant.** Removed constructs are reported with a hint on what to use instead:
  `dynamic()` (with a quick-fix), `cflowbelow()`, the `?` wildcard, `#[Aspect]` (quick-fix: remove) and
  `#[DeclareError]`.
- 🔁 **Refactor with confidence.** Class and member names in matching rules take part in **Find Usages** and
  **Rename**: rename a class or method and every rule that names it follows.
- 🎨 **Your colors.** Every token of the rule language has its own color in
  **Settings > Editor > Color Scheme > Go! AOP Pointcut query**.
- 📇 **Fast on large projects.** A file-based index of every compiled rule powers navigation and gutter icons across
  the whole project.
- 📄 **Standalone `.goaop` files** with the same language support, for snippets, docs and tooling.

📚 New to Go! AOP? Start with the [documentation](https://aopphp.com/docs/) or try rules live in the
[pointcut playground](https://aopphp.com/pointcut/playground/).
<!-- Plugin description end -->

---

## 👀 At a glance

Your service keeps only its business logic:

```php
namespace App;

use App\Attribute\Transactional;

final class OrderService
{
    #[Transactional]
    public function placeOrder(Order $order): void { /* business logic only */ }
}
```

The behavior lives in a behavior class (an *aspect*, in the API), and the plugin works on both sides:

```php
namespace App\Aspect;

final class TransactionAspect implements Aspect
{
    // 💉 The rule is highlighted, completed and checked as you type
    #[Around('@execution(App\Attribute\Transactional)')]
    // 🧭 Gutter icon: "Attached to '\App\OrderService.placeOrder'", one click away
    public function inTransaction(MethodInvocation $invocation): mixed
    {
        // begin, $invocation->proceed(), commit or roll back
    }
}
```

Back in `OrderService`, the gutter icon next to `placeOrder()` says *Behavior
'\App\Aspect\TransactionAspect.inTransaction' is attached here* and takes you to it. With several behaviors on one
method, the icon opens a list of all of them.

## 📖 Words you will see

Go! AOP's API keeps the classic aspect-oriented names, so the plugin shows the everyday word and the API name where
it helps you connect the two, like the [documentation](https://aopphp.com/docs/behaviors/#terms-on-this-page):

| In the plugin and the docs | In the API   | What it is                                                                                     |
|----------------------------|--------------|------------------------------------------------------------------------------------------------|
| Behavior class             | Aspect       | A class that implements `Go\Aop\Aspect` and groups related behaviors                           |
| Behavior (middleware)      | Advice       | A public method with `#[Before]`, `#[After]`, `#[AfterThrowing]` or `#[Around]`                |
| Matching rule              | Pointcut     | The expression in that attribute that selects where the behavior runs                          |
| Named rule                 | Pointcut     | A method with `#[Pointcut]` whose rule other rules reuse, e.g. `$this->publicMethods`          |
| Call context               | Joinpoint    | The intercepted call, property access or object creation passed to the behavior                |
| Class extension            | Introduction | An interface and a trait added to existing classes with `#[DeclareParents]`                    |

## 📦 Installation

**From the JetBrains Marketplace (recommended)**

<kbd>Settings</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd> > search **"Go! AOP"** > <kbd>Install</kbd>

Or install directly: [plugins.jetbrains.com/plugin/7785](https://plugins.jetbrains.com/plugin/7785)

**Manually**

Download the [latest release](https://github.com/goaop/idea-plugin/releases/latest) and install via:

<kbd>Settings</kbd> > <kbd>Plugins</kbd> > <kbd>⚙</kbd> > <kbd>Install Plugin from Disk…</kbd>

**🤝 Suggest the plugin to everyone working on your project**

The plugin declares support for the `goaop/framework` Composer package, so the IDE can suggest it for projects that
require the framework once PhpStorm collects Composer dependencies for plugin suggestions.

To have the IDE prompt for the plugin today, mark it as required for your project: <kbd>Settings</kbd> >
<kbd>Appearance & Behavior</kbd> > <kbd>Required Plugins</kbd> > <kbd>+</kbd> > **Go! AOP Framework**, or
commit `.idea/externalDependencies.xml` with:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project version="4">
  <component name="ExternalDependencies">
    <plugin id="com.aopphp.go.framework" />
  </component>
</project>
```

Anyone who opens the project without the plugin then gets a notification with a one-click install.

## 🔗 Go! AOP links

- 🌐 [aopphp.com](https://aopphp.com): what Go! AOP does, feature by feature
- 📚 [Documentation](https://aopphp.com/docs/): [Getting Started](https://aopphp.com/docs/getting-started/) and
  [Behaviors & Matching Rules](https://aopphp.com/docs/behaviors/)
- 🧪 [Pointcut playground](https://aopphp.com/pointcut/playground/): write a rule and see what it matches
- 🐘 [goaop/framework](https://github.com/goaop/framework): the framework itself

## 🛠️ Development

### Build & Run

```bash
# Launch a sandboxed IDE with the plugin loaded
./gradlew runIde

# Build the distributable ZIP
./gradlew buildPlugin

# Verify compatibility across IDE versions
./gradlew runPluginVerifier
```

### Testing

```bash
# Run all tests
./gradlew test

# Run a specific test class
./gradlew test --tests "com.aopphp.go.SomeTestClass"

# Run tests with code coverage
./gradlew test koverXmlReport
```

Coverage report: `build/reports/kover/report.xml`

### Test Structure

| Package       | Description                                                               |
|---------------|---------------------------------------------------------------------------|
| `parser/`     | Lexer and parser tests (`LexerTestCase` / `ParsingTestCase`)              |
| `pointcut/`   | Pointcut matching logic (And/Or/Not, Signature, Attribute…)               |
| `util/`       | Utility class tests (`PhpClassUtil`, `PluginUtil`, `AttributeTargetUtil`) |
| `annotator/`  | IDE integration tests for rule errors and migration hints                 |
| `inspection/` | IDE integration tests for the PHP inspections of behavior classes         |
| `completion/` | IDE integration tests for keyword and modifier completion                 |
| `injector/`   | IDE integration tests for language injection into PHP attributes          |

Test fixtures (`.goaop` files) live in `src/test/testData/parser/`.

---

💖 Go! AOP is open source. If it saves you time, consider [sponsoring its development](https://github.com/sponsors/lisachenko).

Plugin based on the [IntelliJ Platform Plugin Template][template].

[template]: https://github.com/JetBrains/intellij-platform-plugin-template
