# Compose inside Fragment – Navigation Demo

This project demonstrates **how to integrate Jetpack Compose into an existing Fragment-based application** that uses **XML layouts + Jetpack Navigation**, without migrating the whole app to Compose.

The **sole goal** is to show:

* how to host a composable inside a `Fragment`
* how to navigate **Fragment → Compose Fragment → Fragment**
* how the **back stack behaves correctly** (push vs pop)
* how to avoid common pitfalls (double toolbars, duplicate back buttons, infinite back stack growth)

---

## What this project is (and is not)

### This project **is**

* A **minimal demonstration** of Compose-in-Fragment integration
* Using **classic XML Fragments + NavHostFragment**
* Showing **correct back navigation behavior**
* Compatible with **Kotlin 2.0+**
* Safe for **fragment recreation / state restore**

### This project **is not**

* A full Compose app
* A Compose Navigation example
* A UI/UX showcase
* A DI / architecture sample
* A theming / toolbar customization guide

---

## Navigation flow

```
FirstFragment (XML)
 ---> SecondFragment (XML)
 ---> AiFragment (Compose)
          ----> SecondFragment (XML)
```

Back behavior:

* `Second -> Back` returns to **whoever opened it**
* No fragment duplication
* No infinite back stack growth

---

## Key idea

> **Compose is hosted inside a Fragment using `ComposeView`**
> The Fragment remains fully managed by the Navigation Component.

This allows:

* incremental migration
* zero changes to existing navigation graph
* predictable lifecycle behavior

---

## Core implementation

### `AiFragment`

```kotlin
class AiFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )

            setContent {
                MaterialTheme {
                    AiScreen(
                        onNavigateToSecond = {
                            findNavController()
                                .navigate(R.id.action_AiFragment_to_SecondFragment)
                        }
                    )
                }
            }
        }
    }
}
```

### Why this matters

* `ComposeView` lets Compose live inside the Fragment lifecycle
* `DisposeOnViewTreeLifecycleDestroyed` prevents:

  * leaked compositions
  * duplicate collectors
  * zombie recompositions after navigation
* Navigation is still **fragment-driven**, not Compose-driven

---

## Navigation graph (simplified)

```xml
<fragment
    android:id="@+id/FirstFragment"
    android:name="com.example.fragments.FirstFragment">

    <action
        android:id="@+id/action_FirstFragment_to_AiFragment"
        app:destination="@id/AiFragment" />
</fragment>

<fragment
    android:id="@+id/AiFragment"
    android:name="com.example.fragments.AiFragment">

    <action
        android:id="@+id/action_AiFragment_to_SecondFragment"
        app:destination="@id/SecondFragment" />
</fragment>

<fragment
    android:id="@+id/SecondFragment"
    android:name="com.example.fragments.SecondFragment" />
```

Important:

* **No “back” actions** in the graph
* Back is handled via:

  * system back
  * `NavController.navigateUp()`

---

## Kotlin / Compose setup

* Kotlin: **2.0+**
* Compose Compiler: **via Kotlin Compose plugin**
* No `kotlinCompilerExtensionVersion` is set manually

```kotlin
plugins {
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.composeCompiler)
}
```

This avoids version mismatches and runtime issues.

---

## Common pitfalls this demo avoids

### Double toolbars

* The Activity owns the toolbar
* Compose screen does **not** create a `TopAppBar`

### Infinite back stack growth

* No “navigate back” actions
* Back always pops (`navigateUp()`)

### Fragment recreation crashes

* No work done in constructors or `init {}` blocks
* No early `requireContext()` usage

### Leaking compositions

* Correct `ViewCompositionStrategy` is used

---

## When to use this approach

This pattern is ideal when:

* you already have a Fragment-based app
* you want to introduce Compose gradually
* you don’t want to migrate navigation yet
* you need predictable back stack behavior

---

## When *not* to use this approach

If:

* your app is already Compose-first
* you plan to use Compose Navigation everywhere
* you don’t need Fragments anymore

Then a pure Compose setup is simpler.

---

## Summary

This project shows the **safest and simplest** way to:

> **Embed Compose into an existing Fragment navigation flow without breaking anything.**

Use it as a reference, not a framework.

