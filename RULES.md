# RULES.md

## Code Quality and Structure
1. **File Length Limit**: No source file may exceed **350 lines of code**. Split large controllers or classes into DAOs, helpers, or sub-components.
2. **Comments and Documentation**:
   - Add concise Javadoc comments to all public classes and methods.
   - Add brief inline comments explaining non-obvious logic ("why", not "what").
   - Do not use emojis in code, comments, or documentation.
3. **Database Access**:
   - Never hardcode database credentials in Java source files. Load them from `db.properties` or environment variables.
   - Keep all SQL queries inside `dao/` classes, never inside JavaFX controllers.
   - Always use `PreparedStatement` and `try-with-resources` for JDBC connections, statements, and result sets.
4. **UI and Controllers**:
   - Consolidate duplicate controllers and FXML views.
   - Use shared helpers (`UIHelper`) for repeated alerts, dialogs, and scene navigation.

## Git Workflow
- **Never commit directly to `main`**.
- Create a feature or refactor branch off `main` for each PR.
- Work **commit by commit**: do not bundle multiple planned commits or PRs in one go; stop after each commit for review.
- Keep commits small, focused, and descriptive using conventional prefixes (`chore:`, `feat:`, `refactor:`, `docs:`).
