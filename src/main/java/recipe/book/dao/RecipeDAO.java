package recipe.book.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import recipe.book.Recipe;
import recipe.book.config.DBUtil;

/**
 * Data access object for recipes, saved recipes, and loved recipes.
 */
public class RecipeDAO {

    private static final String SELECT_COLUMNS =
            "id, name, ingredients, description, category, budget, cooking_time, difficulty, image_file";

    /**
     * Returns all recipes in the database.
     */
    public List<Recipe> findAll() throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM recipes";
        List<Recipe> results = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
        }
        return results;
    }

    /**
     * Returns all recipes created by the given user.
     */
    public List<Recipe> findByUserId(int userId) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM recipes WHERE user_id = ?";
        List<Recipe> results = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    /**
     * Searches recipes whose name contains the given term (case-insensitive).
     */
    public List<Recipe> findByNameContaining(String searchTerm) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM recipes WHERE LOWER(name) LIKE ?";
        List<Recipe> results = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + searchTerm.toLowerCase() + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    /**
     * Queries recipes using optional search, category, difficulty, budget, and cooking time filters.
     */
    public List<Recipe> findFiltered(
            String searchTerm,
            List<String> categories,
            List<String> difficulties,
            List<String> budgets,
            Integer minTime,
            Integer maxTime) throws SQLException {

        StringBuilder query = new StringBuilder("SELECT " + SELECT_COLUMNS + " FROM recipes WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            query.append(" AND LOWER(name) LIKE ?");
            params.add("%" + searchTerm.toLowerCase() + "%");
        }
        appendInClause(query, params, "category", categories);
        appendInClause(query, params, "difficulty", difficulties);
        appendInClause(query, params, "budget", budgets);

        if (minTime != null) {
            query.append(" AND cooking_time >= ?");
            params.add(minTime);
        }
        if (maxTime != null) {
            query.append(" AND cooking_time <= ?");
            params.add(maxTime);
        }

        List<Recipe> results = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    /**
     * Returns all recipes saved by the given user.
     */
    public List<Recipe> findSavedByUserId(int userId) throws SQLException {
        String sql = "SELECT r.id, r.name, r.ingredients, r.description, r.category, "
                + "r.budget, r.cooking_time, r.difficulty, r.image_file "
                + "FROM recipes r JOIN saved_recipes s ON r.id = s.recipe_id "
                + "WHERE s.user_id = ?";
        List<Recipe> results = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    /**
     * Inserts a new recipe for the given user.
     */
    public void insert(int userId, Recipe recipe) throws SQLException {
        String sql = "INSERT INTO recipes "
                + "(user_id, name, ingredients, description, category, budget, cooking_time, difficulty, image_file) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, recipe.getName());
            stmt.setString(3, recipe.getIngredients());
            stmt.setString(4, recipe.getDescription());
            stmt.setString(5, recipe.getCategory());
            stmt.setString(6, recipe.getBudget());
            stmt.setInt(7, recipe.getCookingTime());
            stmt.setString(8, recipe.getDifficulty());
            stmt.setString(9, recipe.getImageFile());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing recipe's editable fields.
     */
    public void update(Recipe recipe) throws SQLException {
        String sql = "UPDATE recipes SET name = ?, ingredients = ?, description = ?, "
                + "category = ?, budget = ?, cooking_time = ?, difficulty = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, recipe.getName());
            stmt.setString(2, recipe.getIngredients());
            stmt.setString(3, recipe.getDescription());
            stmt.setString(4, recipe.getCategory());
            stmt.setString(5, recipe.getBudget());
            stmt.setInt(6, recipe.getCookingTime());
            stmt.setString(7, recipe.getDifficulty());
            stmt.setInt(8, recipe.getId());
            stmt.executeUpdate();
        }
    }

    /**
     * Deletes a recipe by ID.
     */
    public void deleteById(int recipeId) throws SQLException {
        String sql = "DELETE FROM recipes WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, recipeId);
            stmt.executeUpdate();
        }
    }

    /**
     * Checks whether the given user has saved the specified recipe.
     */
    public boolean isSaved(int userId, int recipeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM saved_recipes WHERE user_id = ? AND recipe_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, recipeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Saves a recipe for a user if not already saved.
     *
     * @return {@code true} if newly saved, {@code false} if already saved
     */
    public boolean saveRecipe(int userId, int recipeId) throws SQLException {
        if (isSaved(userId, recipeId)) {
            return false;
        }
        String sql = "INSERT INTO saved_recipes (user_id, recipe_id) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, recipeId);
            stmt.executeUpdate();
            return true;
        }
    }

    /**
     * Removes a recipe from a user's saved list.
     */
    public void unsaveRecipe(int userId, int recipeId) throws SQLException {
        String sql = "DELETE FROM saved_recipes WHERE user_id = ? AND recipe_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, recipeId);
            stmt.executeUpdate();
        }
    }

    /**
     * Returns the total number of loves for a recipe.
     */
    public int getLoveCount(int recipeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loved_recipes WHERE recipe_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, recipeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Checks whether the given user has loved the specified recipe.
     */
    public boolean isLoved(int userId, int recipeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loved_recipes WHERE user_id = ? AND recipe_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, recipeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Toggles the love state for a user and recipe.
     *
     * @return {@code true} if the recipe is now loved, {@code false} if unloved
     */
    public boolean toggleLove(int userId, int recipeId) throws SQLException {
        if (isLoved(userId, recipeId)) {
            String deleteSql = "DELETE FROM loved_recipes WHERE user_id = ? AND recipe_id = ?";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, recipeId);
                stmt.executeUpdate();
                return false;
            }
        } else {
            String insertSql = "INSERT INTO loved_recipes (user_id, recipe_id) VALUES (?, ?)";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, recipeId);
                stmt.executeUpdate();
                return true;
            }
        }
    }

    private void appendInClause(StringBuilder query, List<Object> params, String column, List<String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        String placeholders = "?,".repeat(values.size());
        placeholders = placeholders.substring(0, placeholders.length() - 1);
        query.append(" AND ").append(column).append(" IN (").append(placeholders).append(")");
        params.addAll(values);
    }

    private Recipe mapRow(ResultSet rs) throws SQLException {
        return new Recipe(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("ingredients"),
                rs.getString("description"),
                rs.getString("category"),
                rs.getString("budget"),
                rs.getInt("cooking_time"),
                rs.getString("difficulty"),
                rs.getString("image_file")
        );
    }
}
