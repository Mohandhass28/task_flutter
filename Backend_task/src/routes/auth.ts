import { Router } from "express";
import { getProfile, login, register } from "../controllers/authController";
import { authenticateToken } from "../middleware/auth";

const router = Router();

// Public routes
router.post("/register", register);
router.post("/login", login);

// Protected route
router.get("/profile", authenticateToken, getProfile);

export default router;
