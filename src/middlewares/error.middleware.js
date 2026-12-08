// Route yang tidak terdaftar -> 404 JSON
const notFound = (req, res) => {
  res.status(404).json({
    success: false,
    message: `Endpoint ${req.method} ${req.originalUrl} tidak ditemukan`,
  });
};

// Penangkap semua error -> selalu JSON
// eslint-disable-next-line no-unused-vars
const errorHandler = (err, req, res, next) => {
  if (res.headersSent) return next(err);

  // Body JSON tidak valid (dari express.json())
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ success: false, message: 'Format JSON tidak valid' });
  }

  let status = err.status || err.statusCode || 500;
  if (status < 400 || status > 599) status = 500;

  if (status >= 500) console.error(err);

  res.status(status).json({
    success: false,
    // Pesan error internal tidak dibocorkan ke client
    message: status >= 500 ? 'Terjadi kesalahan pada server' : err.message,
  });
};

module.exports = { notFound, errorHandler };
