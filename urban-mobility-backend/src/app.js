import "dotenv/config";
import express from "express";
import cors from "cors";
import { initDatabases } from "./config/db.js";
import authRoutes from "./routes/authRoutes.js";
import serviceRoutes from "./routes/serviceRoutes.js";

const app = express();

const port = process.env.PORT || 3000;

app.use(express.json());
app.use(cors());

app.get("/", (req, res) => {
  res.send("Hello, World!");
});

app.use("/api/v1/auth", authRoutes);
app.use("/api/v1/services", serviceRoutes);

app.get("/api/v1/health", (req, res) => {
  res.status(200).json({
    status: 'UP',
    timestamp: new Date(),
    services: {
      server: 'ONLINE'
    }
  });
});

const startServer = async () => {
  try {
    await initDatabases();
    console.log("✅ All databases connected successfully.");

    app.listen(port, "0.0.0.0", () => {
      console.log(`Server running on port ${port}`);
    });

  } catch (error) {
    console.error("❌ Error initializing databases:", error.message);
    process.exit(1);
  }
};

startServer();

export default app;