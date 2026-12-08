const { body } = require('express-validator');

const STATUS = ['tersedia', 'terjual'];
const MAX_INT = 2147483647;

const noArrayOrObject = (value) => {
  if (value !== null && typeof value === 'object') {
    throw new Error('Nilai tidak boleh berupa array/objek');
  }
  return true;
};

// Aturan per field. `optional` = true dipakai untuk PUT (semua field boleh tidak dikirim).
const rules = (optional) => {
  const field = (name) => (optional ? body(name).optional() : body(name));

  return [
    field('nama')
      .custom(noArrayOrObject).bail()
      .isString().withMessage('Nama hewan harus berupa teks').bail()
      .trim()
      .notEmpty().withMessage('Nama hewan wajib diisi'),

    field('jenis')
      .custom(noArrayOrObject).bail()
      .isString().withMessage('Jenis hewan harus berupa teks').bail()
      .trim()
      .notEmpty().withMessage('Jenis hewan wajib diisi'),

    field('harga')
      .custom(noArrayOrObject).bail()
      .isInt({ min: 1, max: MAX_INT })
      .withMessage(`Harga harus bilangan bulat antara 1 dan ${MAX_INT}`)
      .toInt(),

    // Boleh tidak dikirim atau null, di POST maupun PUT.
    body('tanggal_lahir')
      .optional({ values: 'null' })
      .custom(noArrayOrObject).bail()
      .isDate({ format: 'YYYY-MM-DD', strictMode: true })
      .withMessage('Format tanggal salah (YYYY-MM-DD)'),

    // Status selalu opsional (default di model: 'tersedia').
    body('status')
      .optional()
      .custom(noArrayOrObject).bail()
      .isIn(STATUS)
      .withMessage(`Status hanya boleh: ${STATUS.join(', ')}`),
  ];
};

exports.createHewan = rules(false);
exports.updateHewan = rules(true);
