import mongoose from "mongoose";

const coordinateSchema = new mongoose.Schema({
    latitude: { type: Number, required: true },
    longitude: { type: Number, required: true },
    timestamp: { type: Date, default: Date.now }
}, { _id: false });

const serviceSchema = new mongoose.Schema({
    clientId: { type: Number, required: true },
    driverId: { type: Number, default: null },
    origin: { 
        address: { type: String, required: true },
        latitude: { type: Number, required: true },
        longitude: { type: Number, required: true }
    },
    destination: {
        address: { type: String, required: true },
        latitude: { type: Number, required: true },
        longitude: { type: Number, required: true }
    },
    status: { 
        type: String, 
        enum: ['PENDIENTE', 'ACEPTADO', 'EN_PROGRESO', 'COMPLETADO', 'CANCELADO'],
        default: 'PENDIENTE'
    },
    routeHistory: [coordinateSchema],
    createdAt: { type: Date, default: Date.now },
    updatedAt: { type: Date, default: Date.now }
});

serviceSchema.pre('save', function() {
    this.updatedAt = Date.now();
});

serviceSchema.set('toJSON', {
    transform: (doc, ret) => {
        ret.id = ret._id.toString();
        delete ret._id;              
        delete ret.__v;              
        return ret;
    }
});

const Service = mongoose.model('Service', serviceSchema);
export default Service;