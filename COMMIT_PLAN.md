# COMMIT_PLAN.md

All branches are created from `main`. Never commit directly to `main`.

## PR 1: `chore/maven-and-docs` -> `main`
Goal: Add governance docs and make the project buildable/runnable with `mvn javafx:run`.
- `docs: add AGENTS.md, RULES.md, and COMMIT_PLAN.md`
- `docs: remove emojis from README.md`
- `chore: add pom.xml with JavaFX 17 and MySQL dependencies`
- `chore: migrate source and resources to Maven directory layout`

## PR 2: `refactor/db-and-demo-data` -> `main`
Goal: Externalize DB config, provide schema/demo data, and extract SQL into DAOs.
- `feat(db): add db/schema.sql and db/seed.sql with demo recipes`
- `refactor(config): add DBUtil with externalized db.properties`
- `feat(db): add DatabaseSeeder for automatic schema and demo data on startup`
- `refactor(dao): extract UserDAO and RecipeDAO from controllers`

## PR 3: `refactor/controllers-and-cleanup` -> `main`
Goal: Remove duplicate controllers/FXMLs, extract shared helpers, and enforce the 350-line limit.
- `refactor(util): add UIHelper for shared alerts and scene navigation`
- `refactor(controller): consolidate duplicate recipe details and dashboard controllers`
- `refactor: split oversized files to stay under 350 lines and add comments`

## PR 4: `feat/ui-ux-polish` -> `main`
Goal: Add smooth transitions, hover/press micro-interactions, toast notifications, live search/empty states, and a unified, consistent layout across all views.
- `docs: update COMMIT_PLAN.md with UI/UX polish PR`
- `chore(config): update default db.properties credentials`
- `feat(ui): add scene fade transitions, toast notifications, and card animations`
- `feat(ui): add live search filtering and empty-state feedback`
- `docs: update COMMIT_PLAN.md with full UI consistency overhaul`
- `feat(ui): enforce uniform window size and add shared app-theme.css`
- `feat(ui): redesign login and signup views with centered auth cards`
- `feat(ui): fix layout, padding, and text clipping in gallery, saved, and details views`
- `feat(ui): polish dashboard layout and form spacing`
- `docs: update COMMIT_PLAN.md with PR 5 sidebar redesign roadmap`

## PR 5: `feat/ui-sidebar-redesign` -> `main`
Goal: Upgrade to a 1100x700 Refined Warm Culinary design with a persistent espresso sidebar, visual photo recipe cards with pill badges, and a dedicated Add/Edit Recipe view.
- `feat(ui): widen window to 1100x700 and upgrade app-theme.css to refined culinary palette`
- `feat(ui): upgrade RecipeCardFactory to visual photo cards with pill badges`
- `feat(ui): add persistent sidebar shell and dedicated Add/Edit Recipe view`
- `feat(ui): integrate Browse, Saved, and Recipe Details into the sidebar shell`

## PR 6: `docs/readme-update` -> `main`
Goal: Finalize `README.md` with Maven instructions, DB setup, screenshots, and updated folder structure.
- `docs: update README.md with Maven run steps, DB setup, and structure`

## PR 7: `feat/modern-editorial-ui` -> `main`
Goal: Modernize the UI with an Editorial Culinary Light palette, bundled Playfair Display & Plus Jakarta Sans fonts, SVG icons, staggered card animations, photo hover-zoom, heart pop-bounce, light-rail sidebar, and split-screen Login/Sign Up views.
- `docs: update COMMIT_PLAN.md with PR 7 modern editorial UI roadmap`
- `feat(ui): bundle Playfair Display & Plus Jakarta Sans fonts and upgrade app-theme.css to Editorial Culinary Light`
- `feat(ui): add SVG icon utility, staggered card entrance, image hover-zoom, and heart pop-bounce`
- `feat(ui): upgrade sidebar to light-rail with SVG icons and redesign Login/Sign Up as split-screen editorial views`

## Tags and Releases
- **`v1.0.0` (Legacy Baseline)**: Tagged on pre-refactor commit `1b1fc75` (original NetBeans/Ant version).
- **`v2.0.0-beta.1` (Pre-release after PR 2)**: Externalized DB config (`DBUtil`), DAO layer (`UserDAO`, `RecipeDAO`), `schema.sql`, `seed.sql`, and automatic demo data seeding.
- **`v2.0.0` (Final Release after PR 3, PR 4, PR 5 & PR 6)**: Consolidated controllers/views, <350-line file limit, Javadoc/comments, Maven `mvn javafx:run` support, sidebar UI redesign with photo cards, updated `README.md`, and screenshots.
