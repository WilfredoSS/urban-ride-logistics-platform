import bcrypt from "bcryptjs";
import jwt from "jsonwebtoken";
import { createUser, findUserByEmail } from "../models/userModels.js";

export const register = async (req, res) => {

    const { name, email, password, role_id } = req.body;

    if (!name || !email || !password || !role_id) {
        return res.status(400).json({ message: "Todos los campos son obligatorios" });
    }

    try {
        const existingUser = await findUserByEmail(email);

        if (existingUser) {
            return res.status(400).json({ message: "El correo electrónico ya está en uso" });
        }

        const hashedPassword = await bcrypt.hash(password, 10);

        const userId = await createUser(name, email, hashedPassword, role_id);

        res.status(201).json({ 
            message: "Usuario registrado exitosamente", 
            data: { userId, name, email, role_id }
        });

    } catch (error) {
        console.error("Error al registrar usuario:", error);
        res.status(500).json({ message: "Error interno del servidor al registrar usuario" });
    }
};

export const login = async (req, res) => {

    const { email, password } = req.body;

    if (!email || !password) {
        return res.status(400).json({ message: "Correo electrónico y contraseña son obligatorios" });
    }

    try {
        const user = await findUserByEmail(email);

        if (!user) {
            return res.status(401).json({ message: "Credenciales inválidas (Usuario no encontrado)" });
        }

        const isMatch = await bcrypt.compare(password, user.password);

        if (!isMatch) {
            return res.status(401).json({ message: "Credenciales inválidas (Contraseña incorrecta)" });
        }

        const token = jwt.sign(
            { userId: user.id, role: user.role_name },
            process.env.JWT_SECRET,
            { expiresIn: "24h" }
        );

        res.status(200).json({ 
            message: "Inicio de sesión exitoso", 
            token,
            user: { 
                id: user.id, 
                name: user.name, 
                email: user.email, 
                role: user.role_name 
            }
        });

    } catch (error) {
        console.error("Error al iniciar sesión:", error);
        res.status(500).json({ message: "Error interno del servidor al iniciar sesión" });
    }
};