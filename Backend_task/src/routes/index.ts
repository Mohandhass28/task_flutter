import authRoutes from "./auth";
import express from "express";

const router = express.Router();

// API routes
router.use("/api/auth", authRoutes);

// Health check endpoint
router.get("/", (req, res) => {
  res.json({
    message: "Backend API is running",
    timestamp: new Date().toISOString(),
  });
});

export default router;
