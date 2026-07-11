'use strict';
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const pool = require('../config/db');

const SALT_ROUNDS = 10;

// ── POST /users/signup ─────────────────────────────────────
async function signup(req, res, next) {
  try {
    const { name, email, password, phone, delivery_address } = req.body;

    if (!name || !email || !password) {
      return res.status(400).json({ error: 'name, email, and password are required.' });
    }

    // Check duplicate email
    const [existing] = await pool.query('SELECT id FROM users WHERE email = ?', [email]);
    if (existing.length > 0) {
      return res.status(409).json({ error: 'Email already registered.' });
    }

    const passwordHash = await bcrypt.hash(password, SALT_ROUNDS);

    const [result] = await pool.query(
      'INSERT INTO users (name, email, password_hash, phone, delivery_address) VALUES (?, ?, ?, ?, ?)',
      [name, email, passwordHash, phone || null, delivery_address || null]
    );

    return res.status(201).json({
      id: result.insertId,
      name,
      email,
      phone: phone || null,
      delivery_address: delivery_address || null,
    });
  } catch (err) {
    next(err);
  }
}

// ── POST /users/login ──────────────────────────────────────
async function login(req, res, next) {
  try {
    const { email, password } = req.body;

    if (!email || !password) {
      return res.status(400).json({ error: 'email and password are required.' });
    }

    const [rows] = await pool.query(
      'SELECT id, name, email, password_hash FROM users WHERE email = ?',
      [email]
    );

    if (rows.length === 0) {
      return res.status(401).json({ error: 'Invalid email or password.' });
    }

    const user = rows[0];
    const match = await bcrypt.compare(password, user.password_hash);
    if (!match) {
      return res.status(401).json({ error: 'Invalid email or password.' });
    }

    const expiryMs = parseInt(process.env.JWT_EXPIRY_MS, 10) || 86400000;
    const token = jwt.sign(
      { userId: user.id, email: user.email },
      process.env.JWT_SECRET,
      { expiresIn: Math.floor(expiryMs / 1000) }
    );

    return res.json({
      token,
      user: { id: user.id, name: user.name, email: user.email },
    });
  } catch (err) {
    next(err);
  }
}

// ── GET /users/:id ─────────────────────────────────────────
// Only the token owner may fetch this record (order-service forwards
// the placing user's own token and their own id, so this stays compatible).
async function getUserById(req, res, next) {
  try {
    const { id } = req.params;

    if (String(req.user.userId) !== String(id)) {
      return res.status(403).json({ error: 'You are not allowed to view this user.' });
    }

    const [rows] = await pool.query(
      'SELECT id, name, email, phone, delivery_address, created_at FROM users WHERE id = ?',
      [id]
    );

    if (rows.length === 0) {
      return res.status(404).json({ error: `User with id ${id} not found.` });
    }

    return res.json(rows[0]);
  } catch (err) {
    next(err);
  }
}

// ── GET /users/profile ─────────────────────────────────────
async function getProfile(req, res, next) {
  try {
    const userId = req.user.userId;
    const [rows] = await pool.query(
      'SELECT id, name, email, phone, delivery_address, created_at FROM users WHERE id = ?',
      [userId]
    );

    if (rows.length === 0) {
      return res.status(404).json({ error: 'User not found.' });
    }

    return res.json(rows[0]);
  } catch (err) {
    next(err);
  }
}

module.exports = { signup, login, getUserById, getProfile };
