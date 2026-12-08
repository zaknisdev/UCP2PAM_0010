const { body } = require('express-validator');

// Email hanya di-trim + lowercase (tidak pakai normalizeEmail, karena
// normalizeEmail menghapus titik di alamat gmail sehingga email tersimpan
// berbeda dengan yang diketik user saat login).
const email = () =>
  body('email')
    .isString().withMessage('Format email salah').bail()
    .trim()
    .toLowerCase()
    .isEmail().withMessage('Format email salah');

exports.register = [
  body('username')
    .trim()
    .notEmpty().withMessage('Username wajib diisi')
    .isLength({ min: 3 }).withMessage('Username minimal 3 karakter')
    .custom((value) => {
      if (/\s/.test(value)) {
        throw new Error('Username tidak boleh mengandung spasi');
      }
      return true;
    }),
  email(),
  body('password').isLength({ min: 8 }).withMessage('Password minimal 8 karakter'),
];

exports.login = [
  email(),
  body('password').isString().notEmpty().withMessage('Password wajib diisi'),
];
