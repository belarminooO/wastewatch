<a id="readme-top"></a>

<!-- PROJECT HEADER -->
<div align="center">
  <h3 align="center">WasteWatch</h3>

  <p align="center">
    An Android application that helps families use their food before it expires
    <br />
    <a href="#about-the-project"><strong>Explore the Documentation »</strong></a>
    <br />
    <br />
    <a href="https://github.com/belarminooO/wastewatch/issues">Report Bug</a>
    ·
    <a href="https://github.com/belarminooO/wastewatch/issues">Request Feature</a>
  </p>
</div>

<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
        <li><a href="#features--key-highlights">Features & Key Highlights</a></li>
      </ul>
    </li>
    <li><a href="#architecture">Architecture</a></li>
    <li>
      <a href="#how-it-works">How It Works</a>
      <ul>
        <li><a href="#from-the-barcode-to-the-recipe">From the Barcode to the Recipe</a></li>
      </ul>
    </li>
    <li><a href="#lessons-learned">Lessons Learned</a></li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation--running-locally">Installation & Running Locally</a></li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#contact">Contact</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>

---

<!-- ABOUT THE PROJECT -->
## About The Project

**WasteWatch** is an Android application that helps families to waste less food. It knows what is in the fridge and in the cupboards, warns the family before a product expires and suggests what to cook with it.

Many products are thrown away because nobody remembers them. WasteWatch solves this with little effort for the user: a barcode is enough to add a product, the expiry dates have colours that are easy to understand, and the notifications arrive even when the application is closed. When something must be used soon, **Gemini** creates recipes that give priority to it.

The project was developed from scratch in **2026** for the *Mobile Application Development (Desenvolvimento de Aplicações Móveis)* course at **[ISEL (Instituto Superior de Engenharia de Lisboa)](https://www.isel.pt/)**. It is written in Kotlin with Jetpack Compose and follows the MVVM pattern. The inventory works on the device with Room, and Firebase shares it between the members of a household.

<div align="center">
  <table>
    <tr>
      <td align="center"><img src="preview/home.png" alt="Home" width="240"><br><em>Home</em></td>
      <td align="center"><img src="preview/inventory.png" alt="Inventory" width="240"><br><em>Inventory</em></td>
      <td align="center"><img src="preview/recipes-ai.png" alt="Recipe suggestions" width="240"><br><em>Recipe suggestions</em></td>
    </tr>
  </table>
</div>

### Built With

* ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
* ![Android](https://img.shields.io/badge/Android-34A853?style=for-the-badge&logo=android&logoColor=white)
* ![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
* ![Room](https://img.shields.io/badge/Room-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
* ![Firebase](https://img.shields.io/badge/Firebase-DD2C00?style=for-the-badge&logo=firebase&logoColor=white)
* ![Gemini](https://img.shields.io/badge/Gemini-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white)

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

### Features & Key Highlights

**Smart Inventory:** products are organised by category and location, with colours for the expiry dates.

**Barcode Scanner:** CameraX and ML Kit read the code, and Open Food Facts fills in the product details.

**Expiry Alerts:** WorkManager checks the inventory in the background and sends notifications.

**Recipes with AI:** Gemini suggests recipes and gives priority to the products that expire first.

**Shared Households:** families and groups join with a six-character invitation code, and everyone sees the same inventory.

**Meal Planner and Shopping List:** plan meals and keep track of what is missing.

<div align="center">
  <table>
    <tr>
      <td align="center"><img src="preview/login.png" alt="Login" width="280"><br><em>Login</em></td>
      <td align="center"><img src="preview/shopping.png" alt="Shopping list" width="280"><br><em>Shopping list</em></td>
    </tr>
  </table>
</div>

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- ARCHITECTURE -->
## Architecture

<div align="center">
  <img src="preview/architecture.png" alt="Application architecture" width="800">
  <br>
  <em>Application architecture</em>
</div>

The application follows the MVVM pattern, with dependencies provided by Hilt.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- HOW IT WORKS -->
## How It Works

### From the Barcode to the Recipe

```mermaid
sequenceDiagram
    actor U as User
    participant A as WasteWatch
    participant O as Open Food Facts
    participant R as Room and Firebase
    participant W as WorkManager
    participant G as Gemini
    U->>A: Scan a barcode
    A->>O: Search the product
    O-->>A: Name, brand and picture
    U->>A: Confirm the expiry date
    A->>R: Save in the household inventory
    W->>R: Check the dates in the background
    W-->>U: Notification before it expires
    U->>A: Ask for recipes
    A->>G: Products that expire first
    G-->>A: Suggested recipes
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- LESSONS LEARNED -->
## Lessons Learned

* **Local and remote data:** Room keeps the inventory on the device and Firebase shares it between members.
* **Background work:** WorkManager runs the checks even when the application is closed.
* **Structured AI answers:** a generated recipe must be validated before it is shown.
* **Dates are days, not milliseconds:** a product that expires today is still good until midnight, in the time zone of the user.
* **Declarative interfaces:** with Compose, the screen is a function of the state, so the view models must expose a state that is easy to read.
* **Merge with care:** when two members change the inventory, the application must join both versions without losing products.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- GETTING STARTED -->
## Getting Started

### Prerequisites

* Android Studio with JDK 17 or later
* Android SDK 35
* A device or emulator with Android 8.0 (API 26) or later
* A Gemini API key, for the recipe suggestions

### Installation & Running Locally

1. Clone the repository
   ```bash
   git clone https://github.com/belarminooO/wastewatch.git
   cd wastewatch
   ```
2. Open the `WasteWatch` folder in Android Studio.
3. To use your own Firebase project, replace `WasteWatch/app/google-services.json`.
4. Add the key to `WasteWatch/local.properties`, a file that must not be committed
   ```properties
   gemini.api.key=YOUR_KEY
   ```
5. Sync the project and run the `app` configuration.
6. Run the unit tests (optional)
   ```bash
   cd WasteWatch
   ./gradlew testDebugUnitTest
   ```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- USAGE -->
## Usage

1. Create an account and create or join a household.
2. Add products by hand or with the barcode scanner.
3. Follow the products that expire soon on the home screen.
4. Open the recipes to get ideas for those products.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- CONTACT -->
## Contact

Belarmino Sacate

<img src="https://skillicons.dev/icons?i=linkedin" width="20" alt="LinkedIn"/> [LinkedIn Profile](https://www.linkedin.com/in/belarmino-sacate-1b830037b/)

<img src="https://skillicons.dev/icons?i=gmail" width="20" alt="Email"/> [belarmino.s.bs@gmail.com](mailto:belarmino.s.bs@gmail.com)

Project Link: [https://github.com/belarminooO/wastewatch](https://github.com/belarminooO/wastewatch)

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- ACKNOWLEDGMENTS -->
## Acknowledgments

* [ISEL (Instituto Superior de Engenharia de Lisboa)](https://www.isel.pt/)
* [Open Food Facts](https://world.openfoodfacts.org/)
* [Firebase](https://firebase.google.com/)
* [Android Developers](https://developer.android.com/)

<p align="right">(<a href="#readme-top">back to top</a>)</p>
