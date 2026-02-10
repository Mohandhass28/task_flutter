"use strict";
var __importDefault = (this && this.__importDefault) || function (mod) {
    return (mod && mod.__esModule) ? mod : { "default": mod };
};
Object.defineProperty(exports, "__esModule", { value: true });
const app_1 = __importDefault(require("./app"));
const express_1 = __importDefault(require("express"));
const PORT = process.env.PORT || 3000;
const server = (0, express_1.default)();
// Use the app configuration
server.use(app_1.default);
server.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});
