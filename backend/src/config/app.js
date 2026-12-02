const express = require('express');
const cors = require('cors');
require('dotenv').config();

const db = require('./db');

const app = express();
app.use(cors());
app.use(express.json());

// Endpoint cek koneksi server & database
app.get('/api/health', async (req, res) => {
    try {
        await db.query('SELECT 1')
        res.json({ status: 'ok', message: 'Server Hargaloka & MySQL terhubung!' });
    } catch (error) {
        res.status(500).json({ status: 'error', message: error.message });
    }
});

const PORT = process.env.PORT || 3001;
const authRoutes = require('../routes/authRoutes');
app.use('/api/auth', authRoutes);
app.listen(PORT, () => {
    console.log(`Server berjalan di http://localhost:${PORT}`);
});