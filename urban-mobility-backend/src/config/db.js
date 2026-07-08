import mongoose from "mongoose";
import mysql from "mysql2/promise";
import { initUserTables } from "../models/userModels.js";

const connectMongoDB = async () => {
  try {
        await mongoose.connect(process.env.MONGO_URI);
        console.log('🍃 Conexión exitosa a MongoDB (Operaciones en tiempo real)');
    } catch (error) {
        console.error('❌ Error al conectar a MongoDB:', error.message);
        process.exit(1); // Detiene la aplicación si la base de datos crítica falla
    }
}

const pool = mysql.createPool({
    host: process.env.DB_HOST,
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    database: process.env.DB_NAME,
    port: process.env.DB_PORT || 3306,
    waitForConnections: true,
    connectionLimit: 10,
    queueLimit: 0,
});

const testMySQLConnection = async () => {
    try {
        const connection = await pool.getConnection();
        console.log('🐬 Conexión exitosa a MySQL (Datos transaccionales y roles)');
        connection.release(); // Libera la conexión de vuelta al pool
    } catch (error) {
        console.error('❌ Error al conectar a MySQL:', error.message);
        process.exit(1);
    }
};

const initDatabases = async () => {
    await connectMongoDB();
    await testMySQLConnection();
    await initUserTables();
};

export { initDatabases };
export const dbMySQL = pool;