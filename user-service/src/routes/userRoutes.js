'use strict';
const express = require('express');
const router = express.Router();
const { signup, login, getUserById, getProfile } = require('../controllers/userController');
const { authenticateToken } = require('../middleware/authMiddleware');

// Public routes
router.post('/signup', signup);
router.post('/login', login);

// Protected routes
router.get('/profile', authenticateToken, getProfile);

// Internal route: called by Order Service (pass the user's JWT when calling)
router.get('/:id', authenticateToken, getUserById);

module.exports = router;
