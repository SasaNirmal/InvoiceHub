package com.example.InvoiceHub.service;

import com.example.InvoiceHub.Repository.ClientRepository;
import com.example.InvoiceHub.dto.ClientResponse;
import com.example.InvoiceHub.entity.Client;
import com.example.InvoiceHub.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    public List<ClientResponse> getAllClients(User user) {
        return clientRepository.findByUserOrderByNameAsc(user)
                .stream()
                .map(ClientResponse::from)
                .collect(Collectors.toList());
    }

    public Page<ClientResponse> getAllClientsPaginated(User user, Pageable pageable) {
        return clientRepository.findByUser(user, pageable)
                .map(ClientResponse::from);
    }

    public Page<ClientResponse> searchClients(User user, String searchTerm, Pageable pageable) {
        return clientRepository.findByUserAndSearchTerm(user, searchTerm, pageable)
                .map(ClientResponse::from);
    }

    public Optional<ClientResponse> getClientById(Long id, User user) {
        return clientRepository.findByIdAndUser(id, user)
                .map(ClientResponse::from);
    }

    public ClientResponse createClient(Client client, User user) {
        if (clientRepository.existsByEmailAndUser(client.getEmail(), user)) {
            throw new RuntimeException("Client with this email already exists");
        }

        client.setUser(user);
        Client savedClient = clientRepository.save(client);
        return ClientResponse.from(savedClient);
    }

    public ClientResponse updateClient(Long id, Client clientDetails, User user) {
        Client client = clientRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));

        // Check if email is being changed to an existing one
        if (!client.getEmail().equals(clientDetails.getEmail()) &&
                clientRepository.existsByEmailAndUser(clientDetails.getEmail(), user)) {
            throw new RuntimeException("Client with this email already exists");
        }

        client.setName(clientDetails.getName());
        client.setCompanyName(clientDetails.getCompanyName());
        client.setEmail(clientDetails.getEmail());
        client.setPhone(clientDetails.getPhone());
        client.setAddress(clientDetails.getAddress());
        client.setCity(clientDetails.getCity());
        client.setState(clientDetails.getState());
        client.setZipCode(clientDetails.getZipCode());
        client.setCountry(clientDetails.getCountry());

        Client updatedClient = clientRepository.save(client);
        return ClientResponse.from(updatedClient);
    }

    public void deleteClient(Long id, User user) {
        Client client = clientRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));

        if (client.getInvoices() != null && !client.getInvoices().isEmpty()) {
            throw new RuntimeException("Cannot delete client with existing invoices. Please delete or reassign invoices first.");
        }

        clientRepository.delete(client);
    }

    public boolean existsByEmailAndUser(String email, User user) {
        return clientRepository.existsByEmailAndUser(email, user);
    }
}
