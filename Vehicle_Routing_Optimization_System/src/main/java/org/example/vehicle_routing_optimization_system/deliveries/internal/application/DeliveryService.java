package org.example.vehicle_routing_optimization_system.deliveries.internal.application;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryPlanningData;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.deliveries.internal.domain.model.Delivery;
import org.example.vehicle_routing_optimization_system.exception.ResourceNotFoundException;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.persistence.DeliveryRepository;
import org.example.vehicle_routing_optimization_system.identity.api.IdentityManagement;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService implements DeliveryManagement {

    private final DeliveryRepository deliveryRepository;
    private final CustomerManagement customerManagement;
    private final IdentityManagement identityManagement;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           CustomerManagement customerManagement,
                           IdentityManagement identityManagement) {
        this.deliveryRepository = deliveryRepository;
        this.customerManagement = customerManagement;
        this.identityManagement = identityManagement;
    }

    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    public List<Delivery> getDeliveriesForUser(String email) {
        return identityManagement.findPersonIdByEmail(email)
                .flatMap(customerManagement::findCustomerIdByPersonId)
                .map(deliveryRepository::findByCustomerId)
                .orElseGet(List::of);
    }

    public Optional<Delivery> getDeliveryById(Long id) {
        return deliveryRepository.findById(id);
    }

    public Delivery saveDelivery(Delivery delivery) {
        if (delivery.getCustomerId() == null || !customerManagement.existsById(delivery.getCustomerId())) {
            throw new ResourceNotFoundException("Clientul nu a fost găsit.");
        }
        return deliveryRepository.save(delivery);
    }

    public void deleteDelivery(Long id) {
        if (!deliveryRepository.existsById(id)) throw new ResourceNotFoundException("Livrarea nu a fost găsită.");
        deliveryRepository.deleteById(id);
    }

    public Delivery getRequired(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livrarea cu ID-ul " + id + " nu a fost găsită."));
    }

    @Override
    public Optional<Long> findCustomerIdByDeliveryId(Long deliveryId) {
        return deliveryRepository.findById(deliveryId).map(Delivery::getCustomerId);
    }

    @Override
    public List<DeliveryPlanningData> getDeliveryPlanningData(Collection<Long> deliveryIds) {
        return deliveryRepository.findAllById(deliveryIds).stream()
                .map(delivery -> new DeliveryPlanningData(
                        delivery.getId(),
                        delivery.getQuantity(),
                        delivery.getCustomerId()))
                .toList();
    }
}