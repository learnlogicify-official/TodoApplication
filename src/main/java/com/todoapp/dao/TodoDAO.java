package com.todoapp.dao;

import com.todoapp.model.Todo;
import com.todoapp.util.SimpleDatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Todo operations
 */
public class TodoDAO {
    
    // SQL queries
    private static final String INSERT_TODO = 
        "INSERT INTO todos (title, description, completed, created_at, updated_at) VALUES (?, ?, ?, ?, ?)";
    
    private static final String SELECT_ALL_TODOS = 
        "SELECT * FROM todos ORDER BY created_at DESC";
    
    private static final String SELECT_TODO_BY_ID = 
        "SELECT * FROM todos WHERE id = ?";
    
    private static final String UPDATE_TODO = 
        "UPDATE todos SET title = ?, description = ?, completed = ?, updated_at = ? WHERE id = ?";
    
    private static final String DELETE_TODO = 
        "DELETE FROM todos WHERE id = ?";
    
    private static final String SELECT_TODOS_BY_STATUS = 
        "SELECT * FROM todos WHERE completed = ? ORDER BY created_at DESC";

    /**
     * Create a new todo
     */
    public int createTodo(Todo todo) throws SQLException {
        try (Connection conn = SimpleDatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_TODO, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, todo.getTitle());
            stmt.setString(2, todo.getDescription());
            stmt.setBoolean(3, todo.isCompleted());
            stmt.setTimestamp(4, Timestamp.valueOf(todo.getCreatedAt()));
            stmt.setTimestamp(5, Timestamp.valueOf(todo.getUpdatedAt()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating todo failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Creating todo failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Get all todos
     */
    public List<Todo> getAllTodos() throws SQLException {
        List<Todo> todos = new ArrayList<>();
        
        try (Connection conn = SimpleDatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_TODOS);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                todos.add(mapResultSetToTodo(rs));
            }
        }
        
        return todos;
    }

    /**
     * Get todo by ID
     */
    public Todo getTodoById(int id) throws SQLException {
        try (Connection conn = SimpleDatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_TODO_BY_ID)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTodo(rs);
                }
            }
        }
        
        return null;
    }

    /**
     * Update a todo
     */
    public boolean updateTodo(Todo todo) throws SQLException {
        try (Connection conn = SimpleDatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_TODO)) {
            
            stmt.setString(1, todo.getTitle());
            stmt.setString(2, todo.getDescription());
            stmt.setBoolean(3, todo.isCompleted());
            stmt.setTimestamp(4, Timestamp.valueOf(todo.getUpdatedAt()));
            stmt.setInt(5, todo.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Delete a todo
     */
    public boolean deleteTodo(int id) throws SQLException {
        try (Connection conn = SimpleDatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_TODO)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Get todos by completion status
     */
    public List<Todo> getTodosByStatus(boolean completed) throws SQLException {
        List<Todo> todos = new ArrayList<>();
        
        try (Connection conn = SimpleDatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_TODOS_BY_STATUS)) {
            
            stmt.setBoolean(1, completed);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    todos.add(mapResultSetToTodo(rs));
                }
            }
        }
        
        return todos;
    }

    /**
     * Map ResultSet to Todo object
     */
    private Todo mapResultSetToTodo(ResultSet rs) throws SQLException {
        Todo todo = new Todo();
        todo.setId(rs.getInt("id"));
        todo.setTitle(rs.getString("title"));
        todo.setDescription(rs.getString("description"));
        todo.setCompleted(rs.getBoolean("completed"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            todo.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            todo.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return todo;
    }
}
