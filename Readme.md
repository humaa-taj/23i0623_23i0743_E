# SimpleLang – Lexical Analyzer Project

**Team Members:**

- 23i-0743 (Section E) – Huma Taj
- 23i-0743 (Section E) – Masooma Ali

**Language Name:** SimpleLang  
**File Extension:** `.lang`

---

## Language Specifications

### 1. Identifiers

- Must start with an uppercase letter (`A`–`Z`).
- Followed by zero or more lowercase letters, digits, or underscores.
- Maximum length: 31 characters.
- **Examples:** `Count`, `Variable_name`, `X`, `Total_sum_2024`
- **Invalid:** `count` (starts with lowercase), `_Variable` (starts with underscore), `2Count` (starts with digit), `myVariable` (starts with lowercase).

### 2. Literals

#### Integer Literals

- Optional `+` or `-` sign, followed by one or more digits.
- **Regex:** `[+-]?[0-9]+`
- **Examples:** `42`, `+100`, `-567`, `0`

#### Floating‑Point Literals

- Optional sign, digits, a decimal point, 1–6 fractional digits, and an optional exponent (`e` or `E` with optional sign and digits).
- **Regex:** `[+-]?[0-9]+\.[0-9]{1,6}([eE][+-]?[0-9]+)?`
- **Examples:** `3.14`, `+2.5`, `-0.123456`, `1.5e10`, `2.0E-3`
- **Invalid:** `3.` (missing fractional part), `.14` (missing integer part), `1.2345678` (too many fractional digits).

#### Boolean Literals

- Case‑sensitive: `true` or `false`.

### 3. Punctuators

`( ) { } [ ] , ; :`

### 4. Comments

- **Single‑line:** `##` – everything after `##` until the end of the line is ignored.

### 5. Whitespace

Spaces, tabs, and newlines are ignored (except inside string literals).

---

Here’s a clean, short **Markdown version** for your README 👇

---

# Requirements

- Install **Java Development Kit (JDK 8 or higher)**
- Download **JFlex 1.9.1**
- Make sure you know the path to:

  ```
  jflex-full-1.9.1.jar
  ```

Verify Java installation:

```bash
java -version
javac -version
```

---

# How to Run

## 1️⃣ Generate Scanner (from JFlex)

```bash
java -jar C:\Users\HP\Downloads\jflex-1.9.1\jflex-1.9.1\lib\jflex-full-1.9.1.jar src/scanner.flex
```

## 2️⃣ Compile Java Files

```bash
javac src\*.java
```

## 3️⃣ Run JFlex Scanner

```bash
java -cp src Main test/test1.lang
```

## 4️⃣ Run Manual Scanner

```bash
java -cp src ManualScanner test/test1.lang
```

---
