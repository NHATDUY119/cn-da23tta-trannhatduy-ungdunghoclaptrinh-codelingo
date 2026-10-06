const router = require('express').Router();
const { executeCode } = require('../services/compilerService');
router.post('/run', async (req, res, next) => {
  try { res.json(await executeCode(req.body)); } catch (error) { next(error); }
});
module.exports = router;
