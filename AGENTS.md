# AGENTS.md

## Project Overview
RecipeBook is a JavaFX 17 and MySQL desktop application for managing, browsing, saving, and loving recipes.

## Build and Run
- Build tool: Maven (`pom.xml`)
- Run command: `mvn javafx:run`
- Compile command: `mvn compile`
- Database: MySQL (`recipe_book` schema)

## Target Directory Structure
```text
src/main/
├── java/recipe/book/
│   ├── RecipeBook.java          # Application entry point
│   ├── config/                  # DBUtil and configuration loading
│   ├── model/                   # Domain models (Recipe, User)
│   ├── dao/                     # Data access objects and DatabaseSeeder
│   ├── controller/              # Consolidated JavaFX controllers
│   └── util/                    # Shared utilities (Session, Validator, HashUtil, UIHelper)
└── resources/
    ├── fxml/                    # JavaFX FXML views
    ├── css/                     # Stylesheets
    ├── images/                  # Recipe images
    └── db/                      # schema.sql and seed.sql
```

## Working Guidelines
- Never commit directly to `main`. Always work on a dedicated branch.
- Work **commit by commit**: complete one commit at a time, then stop and wait for user confirmation before starting the next commit or PR.
- In a new chat without prior context, read `AGENTS.md`, `RULES.md`, `COMMIT_PLAN.md`, and check `git status` / `git log -n 5` to resume from the exact current state.
- Follow all rules in `RULES.md` (including the 350-line file limit).
- Follow the branch and commit roadmap in `COMMIT_PLAN.md`.
- Keep all documentation and comments free of emojis.
