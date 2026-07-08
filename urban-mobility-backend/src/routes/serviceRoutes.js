import { Router } from 'express';
import { createService, getPendingServices, acceptService } from '../controllers/serviceController.js';
import { verifyToken, authorizeRoles } from '../middlewares/authMiddleware.js';

const router = Router();

router.use(verifyToken);

router.post('/request', authorizeRoles("CLIENTE"), createService);
router.get('/pending', authorizeRoles("CONDUCTOR"), getPendingServices);
router.patch('/:serviceId/accept', authorizeRoles("CONDUCTOR"), acceptService);

export default router;