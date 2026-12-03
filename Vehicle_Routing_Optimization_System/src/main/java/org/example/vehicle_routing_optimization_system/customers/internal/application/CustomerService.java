package org.example.vehicle_routing_optimization_system.customers.internal.application;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerLocation;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerProfile;
import org.example.vehicle_routing_optimization_system.customers.internal.domain.model.Coordinates;
import org.example.vehicle_routing_optimization_system.customers.internal.domain.model.Customer;
import org.example.vehicle_routing_optimization_system.customers.web.dto.CustomerDTO;
import org.example.vehicle_routing_optimization_system.exception.ResourceNotFoundException;
import org.example.vehicle_routing_optimization_system.customers.internal.infrastructure.persistence.CustomerRepository;
import org.example.vehicle_routing_optimization_system.customers.web.dto.CoordinatesDTO;
import org.example.vehicle_routing_optimization_system.persons.api.PersonDto;
import org.example.vehicle_routing_optimization_system.persons.api.PersonManagement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService implements CustomerManagement {

    private final CustomerRepository customerRepository;
    private final PersonManagement personManagement;

    public CustomerService(CustomerRepository customerRepository, PersonManagement personManagement) {
        this.customerRepository = customerRepository;
        this.personManagement = personManagement;
    }

    public List<CustomerDTO> getAllCustomersDto() {
        return customerRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean hasCustomers() {
        return customerRepository.count() > 0;
    }

    @Override
    @Transactional
    public CustomerProfile createProfile(String name, String email, String phone,
                                         String address, Integer x, Integer y) {
        PersonDto person = personManagement.createPerson(name, email, phone);
        Customer customer = customerRepository.save(
                new Customer(person.id(), address, new Coordinates(x, y)));
        return new CustomerProfile(customer.getId(), person.id());
    }

    public CustomerDTO getCustomerDtoById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Clientul cu ID-ul " + id + " nu a fost găsit."));
        return convertToDTO(customer);
    }

    public CustomerDTO getCustomerDTOById(Long id) {
        return getCustomerDtoById(id);
    }

    public List<CustomerDTO> getAllCustomersDTO() {
        return getAllCustomersDto();
    }

    @Transactional
    public CustomerDTO createCustomer(CustomerDTO dto) {
        CustomerProfile profile = createProfile(dto.getName(), dto.getEmail(), dto.getPhone(),
                dto.getAddress(), dto.getCoordinates().getX(), dto.getCoordinates().getY());
        return convertToDTO(getRequiredCustomer(profile.id()));
    }

    @Transactional
    public CustomerDTO updateCustomer(Long id, CustomerDTO dto) {
        Customer existingCustomer = getRequiredCustomer(id);
        personManagement.updatePerson(existingCustomer.getPersonId(),
                dto.getName(), dto.getEmail(), dto.getPhone());
        existingCustomer.setAddress(dto.getAddress());
        existingCustomer.setCoordinates(dto.getCoordinates() == null ? null :
                new Coordinates(dto.getCoordinates().getX(), dto.getCoordinates().getY()));

        Customer updatedCustomer = customerRepository.save(existingCustomer);
        return convertToDTO(updatedCustomer);
    }

    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Clientul cu ID-ul " + id + " nu a fost găsit pentru ștergere.");
        }
        customerRepository.deleteById(id);
    }

    private CustomerDTO convertToDTO(Customer customer) {
        PersonDto person = personManagement.getPerson(customer.getPersonId());
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(person.name());
        dto.setEmail(person.email());
        dto.setPhone(person.phone());
        dto.setAddress(customer.getAddress());

        if (customer.getCoordinates() != null) {
            CoordinatesDTO coordDto = new CoordinatesDTO();
            coordDto.setX(customer.getCoordinates().getX());
            coordDto.setY(customer.getCoordinates().getY());
            dto.setCoordinates(coordDto);
        }

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findCustomerIdByPersonId(Long personId) {
        return customerRepository.findByPersonId(personId).map(Customer::getId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOwnedByPerson(Long customerId, Long personId) {
        return customerRepository.findById(customerId)
                .map(customer -> customer.getPersonId().equals(personId))
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerLocation getLocation(Long customerId) {
        Customer customer = getRequiredCustomer(customerId);
        return new CustomerLocation(customer.getCoordinates().getX(), customer.getCoordinates().getY());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long customerId) {
        return customerRepository.existsById(customerId);
    }

    private Customer getRequiredCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Clientul cu ID-ul " + id + " nu a fost găsit."));
    }
}