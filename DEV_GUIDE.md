# 🌟 Android Development Guide (Vibe Coding + Kotlin Compose)

Tento dokument definuje globální vývojové zásady, styl kódu a způsob spolupráce s AI asistenty při vývoji Android aplikací.

---

## 🔤 Jazyk & Styl komunikace
- Používej **češtinu pro popisy a vysvětlení**, **angličtinu pro kód, názvy tříd a proměnných**.  
- Komentáře piš **anglicky**, stručně, srozumitelně.  
- Popisy funkcí a UI komponent formátuj jako krátké věty v aktivním tónu.  
- Nepoužívej přehnané omluvy ani přílišnou sebekritiku. Postačí přiznat chybu
- Není třeba mě za všechno, co udělám dobře, chválit

---

## 💻 Technologie & Frameworky
- **Jazyk:** Kotlin  
- **UI:** Jetpack Compose  
- **Design:** Material 3 (M3)  
- **Architektura:** MVVM  
- **Build systém:** Gradle (KTS)  
- **State management:** `remember`, `rememberSaveable`, `ViewModel`  
- **Navigace:** Navigation Compose  
- **Dependency Injection:** Hilt (volitelné)  

---

## 🎨 Code Style & Konvence
- Dodržuj **oficiální Kotlin style guide** (JetBrains).  
- Každý soubor obsahuje **jednu hlavní třídu nebo composable funkci**.  
- Pojmenování:
  - **PascalCase** → názvy tříd a composables  
  - **camelCase** → proměnné a funkce  
  - **UPPER_SNAKE_CASE** → konstanty  
- Nepoužívej „magic values“ → použij `const val` nebo `stringResource()`.  
- Struktura projektu:
  ```
  ui/              → Composable komponenty  
  presentation/    → ViewModely a stavy  
  data/            → Datové modely  
  data/repository/ → Logika pro data / API  
  domain/          → Use cases (pokud existují)
  ```

---

## 🧩 Kontrola & Kvalita kódu

### ✅ Před odevzdáním
1. **Build kontrola:**  
   Ověř, že projekt se buildí bez errorů (`./gradlew build`).
2. **Self-review:**  
   - Jsou názvy jasné a smysluplné?  
   - Není funkce příliš dlouhá?  
   - Používáš `val` místo `var`, kde to jde?  
3. **Čistota kódu:**  
   - Odstraň nevyužité importy a proměnné.  
   - Rozděl složité části na menší funkce.  
4. **Bezpečnost a stabilita:**  
   - Kontroluj `null` hodnoty.  
   - Používej `try/catch` tam, kde může dojít k chybě.  
5. **Testování:**  
   - Spusť aplikaci v emulátoru / zařízení.  
   - Otestuj hlavní uživatelské scénáře.

---

## 🔍 Jak komunikovat s AI

### 🎯 Když žádáš o kód:
- Uveď **kontext** (Kotlin / Compose / Material3 / MVVM).  
- Popiš **účel** komponenty (co má dělat a proč).  
- Požaduj:
  - Kód  
  - Stručné vysvětlení  
  - Upozornění na možné chyby / optimalizace  

📘 **Příklad:**
```
V Kotlin Compose app (Material3, MVVM) vytvoř Composable, který zobrazuje profil uživatele (foto, jméno, bio).  
Použij rememberSaveable pro stav, a popiš možné problémy s recompozicí.
```

---

## 🧠 AI Review Checklist
Při žádosti o code review nech AI posoudit podle těchto kritérií:
- ✅ Kód je čistý, konzistentní a čitelný.  
- ⚙️ Používá správně Compose API (`Modifier`, `State`, `LaunchedEffect`).  
- 🧩 Logika je v `ViewModelu`, ne v UI.  
- 🚫 Žádné mutable proměnné mimo state.  
- ♿ UI je přístupné (kontrast, velikost písma).  
- 🧱 Kód je odolný vůči chybám (null-safety, fallbacky).  

---

## 🧰 Doporučené nástroje
| Nástroj | Účel |
|----------|-------|
| **Lint / Detekt** | Statická analýza a kontrola stylu |
| **Ktlint** | Automatické formátování kódu |
| **Android Studio inspections** | Detekce problémů a optimalizací |
| **Emulátor / Fyzické zařízení** | Testování funkčnosti a UX |

---

## 💬 Ukázkové AI prompty

```
V Kotlin Compose app vytvoř obrazovku s formulářem (email, heslo).  
Po kliknutí na tlačítko zobraz Toast s textem "Login successful".  
Použij Material3 a validate email + password.  
Dodržuj můj code style a vysvětli logiku validace.
```

```
Proveď code review následujícího ViewModelu podle mých globálních zásad.  
Zaměř se na architekturu, názvy proměnných, null-safety a čistotu kódu.
```

---

## 💡 Vibe Coding Principy
1. 🧱 **Jeden úkol = jeden composable / funkce.**  
2. 🎯 **Piš nejdřív jednoduše, pak optimalizuj.**  
3. 🧠 **Nech si AI vysvětlit generovaný kód.**  
4. ⚙️ **Kontroluj a testuj manuálně.**  
5. 💬 **Ptej se „co kdyby“ pro rozšíření nápadů.**

---

*Verze 1.0 — vytvořeno pro Android vývojáře, kteří kombinují AI asistenci a kvalitní vývojové zásady.*
