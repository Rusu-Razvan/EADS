package org.example.deliveryservice.service;

import org.example.deliveryservice.dto.DeliveryRequest;
import org.example.deliveryservice.dto.DeliveryPlanningData;
import org.example.deliveryservice.dto.DeliveryResponse;
import org.example.deliveryservice.entity.Delivery;
import org.example.deliveryservice.repository.DeliveryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    public DeliveryService(DeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    @Transactional
    public List<DeliveryResponse> getDeliveries(Long customerId) {
        List<Delivery> deliveries = customerId == null
                ? deliveryRepository.findAll()
                : deliveryRepository.findByCustomerId(customerId);
        return deliveries.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public DeliveryResponse createDelivery(DeliveryRequest request) {
        Delivery delivery = new Delivery(
                request.quantity(),
                request.notes(),
                request.timestamp(),
                request.customerId());
        return toResponse(deliveryRepository.save(delivery));
    }

    @Transactional(readOnly = true)
    public DeliveryResponse getDelivery(Long id) {
        return toResponse(findRequired(id));
    }

    @Transactional
    public DeliveryResponse updateDelivery(Long id, DeliveryRequest request) {
        Delivery delivery = findRequired(id);
        delivery.setCustomerId(request.customerId());
        delivery.setQuantity(request.quantity());
        delivery.setNotes(request.notes());
        delivery.setTimestamp(request.timestamp());
        return toResponse(deliveryRepository.save(delivery));
    }

    @Transactional(readOnly = true)
    public List<DeliveryPlanningData> getPlanningData(Collection<Long> ids) {
        return deliveryRepository.findAllById(ids).stream()
                .map(delivery -> new DeliveryPlanningData(
                        delivery.getId(),
                        delivery.getQuantity(),
                        delivery.getCustomerId()))
                .toList();
    }

    @Transactional
    public void deleteDelivery(Long id) {
        deliveryRepository.delete(findRequired(id));
    }

    private Delivery findRequired(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new DeliveryNotFoundException(id));
    }

    private DeliveryResponse toResponse(Delivery delivery) {
        return new DeliveryResponse(
                delivery.getId(),
                delivery.getQuantity(),
                delivery.getNotes(),
                delivery.getTimestamp(),
                delivery.getCustomerId());
    }
}
