'use strict';
require('dotenv').config();

const express = require('express');
const userRoutes = require('./src/routes/userRoutes');

const app = express();
const PORT = process.env.SERVER_PORT || 8082;

// ── Middleware ─────────────────────────────────────────────
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Request logger
app.use((req, _res, next) => {
  console.log(`[${new Date().toISOString()}] ${req.method} ${req.originalUrl}`);
  next();
});

// ── Routes ─────────────────────────────────────────────────
app.use('/users', userRoutes);

// Health check
app.get('/health', (_req, res) => res.json({ status: 'UP', service: 'user-service' }));

// 404 handler
app.use((_req, res) => res.status(404).json({ error: 'Route not found' }));

// Global error handler
app.use((err, _req, res, _next) => {
  console.error('[ERROR]', err);
  res.status(err.status || 500).json({
    error: err.message || 'Internal Server Error',
  });
});

// ── Start ──────────────────────────────────────────────────
app.listen(PORT, () => {
  console.log(`[FoodHub] User Service running on port ${PORT}`);
});

module.exports = app;
