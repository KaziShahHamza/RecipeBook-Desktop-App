# RecipeBook - JavaFX Desktop App

A modern personal and social recipe management desktop application built with **JavaFX 17**, **Maven**, and **MySQL**. Designed with an **Editorial Culinary Light** aesthetic using bundled **Playfair Display** and **Plus Jakarta Sans** typography, crisp vector SVG icons, and smooth micro-interactions.

---

## Screenshots

### Login (Split-Screen Editorial)
![Login](docs/screenshots/login.png)

### Browse All Recipes
![Browse All Recipes](docs/screenshots/browse.png)

### My Recipes
![My Recipes](docs/screenshots/my-recipes.png)

### Recipe Details
![Recipe Details](docs/screenshots/recipe-details.png)

### Add / Edit Recipe
![Add New Recipe](docs/screenshots/add-recipe.png)

### Saved Recipes
![Saved Recipes](docs/screenshots/saved.png)

---

## Features

- **Editorial Culinary Light UI**: Alabaster canvas, warm charcoal ink, rich sage green and burnt sienna accents, slim modern scrollbars, and bundled Google Fonts (`Playfair Display` + `Plus Jakarta Sans`).
- **Split-Screen Auth & Unified Guest Mode**: Modern split-screen Login and Sign Up with hashed password storage, Enter-key submission, and asynchronous loading spinners. Guests can explore all recipes in the exact same sidebar shell.
- **Light-Rail Sidebar & Vector Icons**: Persistent navigation rail with crisp SVG icons (`IconFactory`) and smooth fade transitions between views.
- **Dynamic Photo Recipe Cards**: Center-cropped recipe thumbnails with subtle hover-zoom, staggered fade/slide-up entrance animations, cooking-time pills, category/difficulty/budget badges, and pop-bounce SVG heart love toggles.
- **Full Recipe CRUD**: Dedicated Add / Edit Recipe form with validation, photo preview/upload, and one-click deletion.
- **Live Search & Multi-Filter**: Filter by name, category (`Breakfast`, `Lunch`, `Dinner`), difficulty (`Easy`, `Medium`, `Hard`), budget, and cooking time range.
- **Automatic Demo Seeding**: Creates the `recipe_book` schema and populates sample recipes on first startup.

---

## Requirements

- **Java 17** or newer
- **Apache Maven 3.8+**
- **MySQL Server 8.0+** (or MariaDB)

---

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/KaziShahHamza/RecipeBook-Desktop-App.git
cd RecipeBook-Desktop-App
```

### 2. Configure Database Credentials

Create or update `src/main/resources/db.properties` with your local MySQL credentials (or provide `DB_URL`, `DB_USER`, and `DB_PASSWORD` as environment variables):

```properties
db.url=jdbc:mysql://localhost:3306/recipe_book?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
db.user=root
db.password=your_password
```

On first launch, `DatabaseSeeder` automatically runs `src/main/resources/db/schema.sql` and `src/main/resources/db/seed.sql` to create the tables (`users`, `recipes`, `saved_recipes`, `loved_recipes`) and insert demo data.

### 3. Build and Run with Maven

```bash
mvn compile
mvn javafx:run
```

---

## Project Structure

```text
RecipeBook-Desktop-App/
├── pom.xml
├── docs/
│   └── screenshots/             # Application screenshots
└── src/main/
    ├── java/recipe/book/
    │   ├── RecipeBook.java      # Application entry point & font loader
    │   ├── config/              # DBUtil and externalized db.properties loading
    │   ├── dao/                 # UserDAO, RecipeDAO, and DatabaseSeeder
    │   ├── util/                # UIHelper, RecipeCardFactory, and IconFactory
    │   └── *.java               # JavaFX controllers, Recipe model, Session, Validator, HashUtil
    └── resources/
        ├── db.properties        # Database connection configuration
        ├── db/                  # schema.sql and seed.sql
        ├── fonts/               # Bundled Playfair Display & Plus Jakarta Sans TTFs
        ├── images/              # Recipe photos
        └── recipe/book/         # FXML views and app-theme.css
```

---

## Contact

- **Author**: Kazi Shah Hamza
- **Email**: kazishahhamza01@gmail.com
