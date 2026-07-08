import Service from "../models/serviceModel.js";

export const createService = async (req, res) => {
    const { origin, destination } = req.body;

    if (!origin || !destination) {
        return res.status(400).json({ message: "Los datos de origen y destino son requeridos" });
    }

    try {
        const newService = new Service({
            clientId: req.user.userId,
            origin,
            destination
        });

        await newService.save();
        res.status(201).json({ message: "Servicio creado exitosamente", service: newService });
    } catch (error) {
        console.error("Error al crear el servicio en MongoDB:", error);
        res.status(500).json({ message: "Error interno del servidor al crear el servicio" });
    }
};

export const getPendingServices = async (req, res) => {
    try {
        const pendingServices = await Service.find({ status: "PENDIENTE" }).sort({ createdAt: -1 });
        res.status(200).json({ services: pendingServices });
    } catch (error) {
        console.error("Error al obtener los servicios pendientes en MongoDB:", error);
        res.status(500).json({ message: "Error interno del servidor al obtener los servicios pendientes" });
    }
};

export const acceptService = async (req, res) => {
    const { serviceId } = req.params;
    const driverId = req.user.userId;

    try {
        const service = await Service.findById(serviceId);

        if (!service) {
            return res.status(404).json({ message: "Servicio no encontrado" });
        }

        if (service.status !== "PENDIENTE") {
            return res.status(400).json({ message: "El servicio no está en estado pendiente" });
        }

        service.status = "ACEPTADO";
        service.driverId = driverId;

        service.routeHistory.push({
            latitude: service.origin.latitude,
            longitude: service.origin.longitude,
        });

        await service.save();
        res.status(200).json({ message: "Servicio asignado correctamente al conductor", service });
    } catch (error) {
        console.error("Error al aceptar el servicio en MongoDB:", error);
        res.status(500).json({ message: "Error interno del servidor al aceptar el servicio" });
    }
};
