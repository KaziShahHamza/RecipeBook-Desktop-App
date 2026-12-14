# RecipeBook - JavaFX Desktop App

A personal and social recipe management desktop application built with **JavaFX 17**, **Maven**, and **MySQL**. Users can sign up, log in, create and manage their own recipes with photos, browse all community dishes with live search and filters, bookmark favorites, and love recipes.

---

## Screenshots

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

### Login
![Login](docs/screenshots/login.png)

---

## Features

- **Authentication & Guest Mode**: Sign up and log in with hashed password storage, Enter-key submission, and asynchronous loading feedback. Guests can browse all recipes and view details in the same unified sidebar shell.
- **Persistent Sidebar Shell**: Refined Warm Culinary theme (`1170x700`) with an espresso navigation sidebar and smooth fade transitions across views.
- **Visual Photo Recipe Cards**: Center-cropped recipe thumbnails with cooking-time overlay pills, category/difficulty/budget badges, and social-media style heart love toggles.
- **Full Recipe CRUD**: Dedicated Add / Edit Recipe form with validation, photo preview/upload, and one-click deletion.
- **Live Search & Multi-Filter**: Filter by name, category (`Breakfast`, `Lunch`, `Dinner`), difficulty (`Easy`, `Medium`, `Hard`), budget, and cooking time range.
- **Saved Recipes**: Bookmark dishes and manage your saved collection in a dedicated tab.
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
    │   ├── RecipeBook.java      # Application entry point
    │   ├── config/              # DBUtil and externalized db.properties loading
    │   ├── dao/                 # UserDAO, RecipeDAO, and DatabaseSeeder
    │   ├── util/                # UIHelper and RecipeCardFactory
    │   └── *.java               # JavaFX controllers, Recipe model, Session, Validator, HashUtil
    └── resources/
        ├── db.properties        # Database connection configuration
        ├── db/                  # schema.sql and seed.sql
        ├── images/              # Recipe photos
        └── recipe/book/         # FXML views and app-theme.css
```

---

## Contact

- **Author**: Kazi Shah Hamza
- **Email**: kazishahhamza01@gmail.com
