import { dbMySQL } from "../config/db.js";

export const initUserTables = async () => {
    const createRolesTable = `
        CREATE TABLE IF NOT EXISTS roles (
            id INT AUTO_INCREMENT PRIMARY KEY,
            name VARCHAR(50) NOT NULL UNIQUE,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        );
    `;

    const createUsersTable = `
        CREATE TABLE IF NOT EXISTS users (
            id INT AUTO_INCREMENT PRIMARY KEY,
            name VARCHAR(100) NOT NULL,
            email VARCHAR(100) NOT NULL UNIQUE,
            password VARCHAR(255) NOT NULL,
            role_id INT NOT NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE RESTRICT
        );
    `;

    const seedRoles = `
        INSERT IGNORE INTO roles (id, name) VALUES 
        (1, 'CLIENTE'), 
        (2, 'CONDUCTOR');
    `;

    try {
        await dbMySQL.query(createRolesTable);
        await dbMySQL.query(createUsersTable);
        await dbMySQL.query(seedRoles);
        console.log('🐬 Tablas de MySQL (roles y users) verificadas/creadas con éxito');
    } catch (error) {
        console.error("❌ Error al crear las tablas o insertar roles:", error.message);
        throw error;
    }
}

export const createUser = async (name, email, password, role_id) => {
    const query = 'INSERT INTO users (name, email, password, role_id) VALUES (?, ?, ?, ?)';
    const [result] = await dbMySQL.query(query, [name, email, password, role_id]);
    return result.insertId;
};

export const findUserByEmail = async (email) => {
    const query = `
        SELECT u.*, r.name AS role_name 
        FROM users u 
        JOIN roles r ON u.role_id = r.id 
        WHERE u.email = ?
    `;
    const [rows] = await dbMySQL.query(query, [email]);
    return rows[0];
}